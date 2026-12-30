package com.sidr.launcher.domain.ai

import com.sidr.launcher.domain.ai.OutboundContextPolicy.AllowedContext
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.memory.chat.LearnFromChatUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Outbound-context guard for [PromptContextBuilder] (Block L / Fork P5-3, fail-closed).
 *
 * Proves the builder assembles only allow-listed context and that the privacy denylist is scanned
 * over **static, non-user-controlled text only** — never over the user's typed command (which is
 * legitimate free text and may contain any word). Reflection-free: hand-synced inventories +
 * literal denylist scans + constructed sentinels (Phase-4 `PrivacyInventoryGuardTest` pattern).
 */
class AiRequestGuardTest {

    @Test
    fun `allow-list holds exactly the vetted categories`() {
        // Positive allow-list: adding a category is a deliberate, reviewed change. If a new context
        // source is wired in without being allow-listed here, this fails closed. A4′ phase 3a replaced
        // the router's schema category with AUTHORED_TOOL_SCHEMA (ADR 1 of the phase) — the assistant's own CHAT_TURNS came with task 11.
        assertEquals(
            setOf(
                AllowedContext.USER_COMMAND,
                AllowedContext.STATIC_SYSTEM_PROMPT,
                AllowedContext.GENERATION_LIMITS,
                AllowedContext.AUTHORED_TOOL_SCHEMA,
                AllowedContext.CHAT_TURNS,
                AllowedContext.USER_FACTS,
                AllowedContext.USER_INSTRUCTIONS,
            ),
            OutboundContextPolicy.ALLOWED,
        )
    }

    @Test
    fun `no allow-listed category name is a forbidden context source`() {
        val violations = OutboundContextPolicy.ALLOWED.flatMap { category ->
            val name = category.name
            OutboundContextPolicy.FORBIDDEN_CONTEXT_TERMS
                .filter { term -> name.contains(term, ignoreCase = true) }
                .map { term -> name to term }
        }
        if (violations.isNotEmpty()) {
            val detail = violations.joinToString("\n") { (name, term) ->
                "  allowed category \"$name\" contains forbidden context term \"$term\"" }
            fail("Allow-listed category names a forbidden context source:\n$detail")
        }
    }

    @Test
    fun `static system prompt contains no forbidden context term`() {
        // Denylist scanned over the static, builder-injected text ONLY (never user content).
        val prompt = with(PromptContextBuilder) { DEFAULT_SYSTEM_PROMPT + MEMORY_ON + MEMORY_OFF + INSTRUCTIONS_HEADING + FACTS_HEADING } +
            LearnFromChatUseCase.INSTRUCTION
        val hits = OutboundContextPolicy.FORBIDDEN_CONTEXT_TERMS
            .filter { term -> prompt.contains(term, ignoreCase = true) }
        if (hits.isNotEmpty()) {
            fail("our static text leaks forbidden context term(s): $hits")
        }
    }

    @Test
    fun `build adds no hidden context - exactly one verbatim USER message, static system, null model`() {
        val sentinel = "<<SENTINEL_CMD>>"
        val request = PromptContextBuilder().build(listOf(ChatTurn(AiRole.USER, sentinel)))!!

        // Exactly one message, USER role, content verbatim — no ASSISTANT or system-as-message smuggling.
        assertEquals(1, request.messages.size)
        assertEquals(AiRole.USER, request.messages.single().role)
        assertEquals(sentinel, request.messages.single().content)

        // Static system prompt, no pinned model, no extra outbound surface.
        assertEquals(with(PromptContextBuilder) { "$DEFAULT_SYSTEM_PROMPT\n\n$MEMORY_ON" }, request.system)
        assertNull(request.model)
        assertTrue(request.stopSequences.isEmpty())
        assertEquals(PromptContextBuilder.DEFAULT_MAX_OUTPUT_TOKENS, request.maxOutputTokens)
    }

    /** One chat's turns, verbatim and in order; the reply being replaced, blank turns and what is past the ceiling stay. */
    @Test
    fun `a chat goes as its own turns, ending with the last question`() {
        fun ask(text: String) = ChatTurn(AiRole.USER, text)
        fun reply(text: String, state: ReplyState = ReplyState.COMPLETE) = ChatTurn(AiRole.ASSISTANT, text, state)
        fun sent(vararg turns: ChatTurn, ceiling: Int = 1_000) =
            PromptContextBuilder(maxChatChars = ceiling).build(turns.toList())?.messages?.map { it.role to it.content }

        assertEquals(
            listOf(AiRole.USER to "q1", AiRole.ASSISTANT to "a1", AiRole.USER to "q2"),
            sent(ask("q1"), reply("a1", ReplyState.CUT), ask("q2"), reply("the reply being replaced")),
        )
        // A question that got no reply, and a refusal with no text: no two messages of one role in a row.
        assertEquals(listOf(AiRole.USER to "q1\n\nq2"), sent(ask("q1"), reply("", ReplyState.REFUSED), ask("q2")))
        // From the end, whole turns, never starting with a reply; the last question goes whatever its length.
        assertEquals(listOf(AiRole.USER to "q2222"), sent(ask("q1111"), reply("a1111"), ask("q2222"), ceiling = 12))
        assertEquals(listOf(AiRole.USER to "q2222"), sent(ask("q1111"), ask("q2222"), ceiling = 1))
        assertNull(sent())
        assertNull(sent(reply("a reply with no question")))
    }

    @Test
    fun `user content is passed through unfiltered - a denylist word in the command survives`() {
        // Regression guard against an over-eager filter that would corrupt legitimate commands:
        // the denylist must NEVER be applied to user content. "calendar" is a FORBIDDEN_CONTEXT_TERM
        // yet is perfectly legal inside a user's typed command.
        val command = "open my calendar"
        val request = PromptContextBuilder().build(listOf(ChatTurn(AiRole.USER, command)))!!
        assertEquals(command, request.messages.single().content)
        assertTrue(
            "user command must be preserved verbatim, denylist not applied to it",
            request.messages.single().content.contains("calendar"),
        )
    }

    /**
     * Block U5 fix: closes a gap in the guard's own enforcement. [OutboundContextPolicy.OUTBOUND_FIELD_NAMES]
     * was a hand-maintained literal set with nothing reflecting it against [AiRequest]'s real declared
     * fields — a field added to [AiRequest] without a matching update here would compile, run, and stay
     * green under every existing test, while silently widening the outbound surface. This test makes that
     * scenario fail: it reflects over [AiRequest]'s actual declared instance fields and asserts the set
     * equals the hand-maintained inventory, so the two can never drift apart unnoticed.
     */
    @Test
    fun `AiRequest's actual declared fields exactly match OUTBOUND_FIELD_NAMES (no hand-maintained drift)`() {
        val declaredFieldNames = AiRequest::class.java.declaredFields
            .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }
            .map { it.name }
            .toSet()
        assertEquals(OutboundContextPolicy.OUTBOUND_FIELD_NAMES, declaredFieldNames)
    }

    /**
     * Same fix, for [AiError]: a sealed interface, so the "fields" are the union of every declared
     * subtype's instance fields ([AiError.RateLimited.retryAfterMs], [AiError.Network.detail],
     * [AiError.ServerError.statusCode], [AiError.InvalidRequest.detail], [AiError.Unknown.detail] — the
     * data-object variants contribute none). Reflects over the real nested classes rather than trusting
     * the hand-maintained [OutboundContextPolicy.AIERROR_FIELD_NAMES] set in isolation.
     *
     * [AiError::class.java.declaredClasses] only enumerates classes nested *inside* [AiError]'s own
     * `.class` file — it would silently miss a variant declared as a top-level sibling elsewhere in the
     * package (Kotlin sealed interfaces permit same-module subtypes, not just nested ones). The subtype
     * **count** is pinned below as a second, independent check: today all 11 variants
     * (`Offline`/`MissingCredentials`/`Unauthorized`/`RateLimited`/`Timeout`/`Network`/`ServerError`/
     * `InvalidRequest`/`InsecureTransport`/`EnclaveUnverified`/`Unknown`) are nested in `AiError.kt` (verified by `grep ": AiError"` repo-wide —
     * the only non-nested hits are the `AiChunk.Failed(error: AiError)` field-type reference and a
     * `mapHttpError(...): AiError` return-type annotation, neither a class declaration). If a future
     * variant were added outside the nested set, this count assertion fails even though the field-name
     * scan above would silently miss it — the two checks together close the gap a single one would leave.
     */
    @Test
    fun `AiError's actual declared fields across all subtypes exactly match AIERROR_FIELD_NAMES (no hand-maintained drift)`() {
        val subtypes = AiError::class.java.declaredClasses
        assertEquals(
            "AiError's nested-subtype count drifted — a variant may have been added outside declaredClasses' " +
                "reach (a top-level sibling), which would make the field-name scan below silently incomplete",
            11,
            subtypes.size,
        )

        val declaredFieldNames = subtypes
            .flatMap { subtype ->
                subtype.declaredFields
                    .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }
                    .map { it.name }
            }
            .toSet()
        assertEquals(OutboundContextPolicy.AIERROR_FIELD_NAMES, declaredFieldNames)
    }
}
