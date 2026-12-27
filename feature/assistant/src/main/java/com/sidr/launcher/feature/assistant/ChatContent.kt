package com.sidr.launcher.feature.assistant

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import com.sidr.launcher.core.ui.component.EmptyState
import com.sidr.launcher.core.ui.component.SidrActionGate
import com.sidr.launcher.core.ui.component.SidrActionGateType
import com.sidr.launcher.core.ui.component.SidrAssistantComposer
import com.sidr.launcher.core.ui.component.SidrErrorSurface
import com.sidr.launcher.core.ui.component.SidrIconButton
import com.sidr.launcher.core.ui.component.SidrNavigationRow
import com.sidr.launcher.core.ui.component.SidrPrimaryButton
import com.sidr.launcher.core.ui.component.SidrStreamingIndicator
import com.sidr.launcher.core.ui.component.SidrSurfaceAction
import com.sidr.launcher.core.ui.component.SidrTerminalAction
import com.sidr.launcher.core.ui.i18n.sidrString
import com.sidr.launcher.core.ui.primitive.SidrDivider
import com.sidr.launcher.core.ui.primitive.SidrSurface
import com.sidr.launcher.core.ui.primitive.SidrSurfaceTone
import com.sidr.launcher.core.ui.primitive.SidrText
import com.sidr.launcher.core.ui.primitive.SidrTextRole
import com.sidr.launcher.core.ui.theme.SidrShapes
import com.sidr.launcher.core.ui.theme.Spacing
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.Chat
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState

/**
 * One chat, stateless: its turns, the reply that is arriving, and the composer. With no provider or in local-only mode the
 * kept turns stay readable and the composer gives way to the one button that changes that.
 */
@Composable
internal fun AssistantContent(
    uiState: AssistantUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onAnswerAgain: () -> Unit,
    onOpenProvider: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val configured = uiState.form.baseUrl.isNotBlank()
    val canAsk = configured && !uiState.localOnly
    val streaming = uiState.status is AssistantStatus.Streaming
    // «Again» stands under the last turn unless the error surface below already offers it.
    val offerAgain = canAsk && when (val status = uiState.status) {
        AssistantStatus.Idle -> true
        AssistantStatus.Streaming -> false
        is AssistantStatus.Error -> !status.retryable
    }
    val list = rememberLazyListState()

    // The list is laid out from its end, so a growing reply stays in view by itself. Only asking goes to the end: a reply
    // that finishes must not take the user away from what they are reading.
    LaunchedEffect(streaming) { if (streaming) list.scrollToItem(0) }

    Column(
        modifier = modifier.pointerInput(Unit) {
            // A tap on the empty chat area closes the soft keyboard; taps on controls are consumed by them.
            detectTapGestures(onTap = { focusManager.clearFocus() })
        },
    ) {
        LazyColumn(
            state = list,
            reverseLayout = true,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.Top),
        ) {
            item(key = "end") {
                ChatEnd(uiState, canAsk = canAsk, onAnswerAgain = onAnswerAgain, onOpenProvider = onOpenProvider)
            }
            val last = uiState.turns.lastIndex
            itemsIndexed(uiState.turns.asReversed(), key = { index, _ -> last - index }) { index, turn ->
                Turn(turn, onAnswerAgain = onAnswerAgain.takeIf { index == 0 && offerAgain })
            }
        }

        when {
            uiState.localOnly -> SidrPrimaryButton(
                text = sidrString(R.string.assistant_open_settings),
                onClick = onOpenSettings,
                modifier = Modifier.padding(vertical = Spacing.md),
            )
            !configured -> AssistantNoProviderPanel(onOpenProvider, modifier = Modifier.padding(vertical = Spacing.md))
            else -> {
                AssistantStatusLine(form = uiState.form)
                SidrDivider()
                SidrAssistantComposer(
                    value = draft,
                    onValueChange = onDraftChange,
                    onSend = {
                        onSend()
                        focusManager.clearFocus()
                    },
                    sending = streaming,
                    onStop = onStop,
                    modifier = Modifier
                        .imePadding()
                        .padding(vertical = Spacing.sm),
                )
            }
        }
    }
}

/** What stands after the last kept turn: the arriving reply, then its progress or the reason it failed. */
@Composable
private fun ChatEnd(uiState: AssistantUiState, canAsk: Boolean, onAnswerAgain: () -> Unit, onOpenProvider: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        if (uiState.reply.isNotEmpty()) SidrText(text = uiState.reply, role = SidrTextRole.HUMAN_BODY)
        when (val status = uiState.status) {
            AssistantStatus.Idle -> Unit
            AssistantStatus.Streaming -> SidrStreamingIndicator()
            is AssistantStatus.Error -> {
                val presentation = status.toPresentation()
                val whyArg = presentation.whyArg
                SidrErrorSurface(
                    title = sidrString(presentation.title),
                    whatFailed = sidrString(presentation.whatFailed),
                    // The mapper already picked the value-present / value-absent key, so this passes
                    // at most one runtime argument and never nests one resource inside another.
                    why = if (whyArg != null) sidrString(presentation.why, whyArg) else sidrString(presentation.why),
                    next = sidrString(presentation.next),
                    primaryAction = presentation.primaryLabel?.takeIf { canAsk }?.let { label ->
                        SidrSurfaceAction(sidrString(label)) {
                            if (status.retryable) onAnswerAgain() else onOpenProvider()
                        }
                    },
                )
            }
        }
    }
}

/** A question stands in a bubble at the end side; a reply is plain text with its actions. Both can be selected. */
@Composable
private fun Turn(turn: ChatTurn, onAnswerAgain: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (turn.role == AiRole.USER) Alignment.End else Alignment.Start,
    ) {
        if (turn.role == AiRole.USER) {
            SidrSurface(
                tone = SidrSurfaceTone.RAISED,
                shape = SidrShapes.medium,
                modifier = Modifier.padding(start = Spacing.xl),
            ) {
                SelectionContainer {
                    SidrText(turn.text, SidrTextRole.HUMAN_BODY, Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm))
                }
            }
        } else if (turn.text.isNotBlank()) {
            SelectionContainer { SidrText(turn.text, SidrTextRole.HUMAN_BODY) }
        }
        when (turn.state) {
            ReplyState.COMPLETE -> Unit
            ReplyState.CUT -> SidrText(sidrString(R.string.assistant_reply_cut), SidrTextRole.PROVENANCE)
            // Refusal is a *successful* terminal state — calm supporting text, never an error surface (spec §7).
            ReplyState.REFUSED -> SidrText(sidrString(R.string.assistant_refusal_note), SidrTextRole.PROVENANCE)
        }
        Row {
            if (turn.role == AiRole.ASSISTANT && turn.text.isNotBlank()) {
                val clipboard = LocalClipboardManager.current
                SidrTerminalAction(
                    text = sidrString(R.string.assistant_copy),
                    onClick = { clipboard.setText(AnnotatedString(turn.text)) },
                )
            }
            if (onAnswerAgain != null) {
                SidrTerminalAction(text = sidrString(R.string.assistant_again), onClick = onAnswerAgain)
            }
        }
    }
}

/** Every kept chat, newest first; each opens and can be deleted, after one question. */
@Composable
internal fun ChatList(
    chats: List<Chat>?,
    onOpen: (ChatId) -> Unit,
    onDelete: (ChatId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var deleting by remember { mutableStateOf<Chat?>(null) }
    Column(modifier = modifier) {
        if (chats != null && chats.isEmpty()) {
            EmptyState(message = sidrString(R.string.assistant_chats_empty), modifier = Modifier.weight(1f))
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(chats.orEmpty(), key = { it.id.value }) { chat ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            SidrNavigationRow(title = chat.title, onClick = { onOpen(chat.id) })
                        }
                        SidrIconButton(
                            icon = Icons.Filled.Delete,
                            contentDescription = sidrString(R.string.assistant_delete_chat, chat.title),
                            onClick = { deleting = chat },
                        )
                    }
                }
            }
        }
        deleting?.let { chat ->
            SidrActionGate(
                type = SidrActionGateType.Destructive,
                title = sidrString(R.string.assistant_delete_chat_title),
                consequence = chat.title,
                confirmLabel = sidrString(R.string.assistant_delete),
                onConfirm = {
                    onDelete(chat.id)
                    deleting = null
                },
                onCancel = { deleting = null },
                modifier = Modifier.padding(vertical = Spacing.md),
            )
        }
    }
}
