package com.sidr.launcher.feature.assistant

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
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
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.core.ui.theme.Spacing
import com.sidr.launcher.domain.ai.AiRole
import com.sidr.launcher.domain.chat.Chat
import com.sidr.launcher.domain.chat.ChatId
import com.sidr.launcher.domain.chat.ChatTurn
import com.sidr.launcher.domain.chat.ReplyState
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.RememberOutcome
import com.sidr.launcher.domain.memory.chat.RememberRequest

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
    onEdit: (Int) -> Unit,
    onCancelEdit: () -> Unit,
    onVoice: () -> Unit,
    onOpenProvider: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val configured = uiState.form.baseUrl.isNotBlank()
    val canAsk = configured && !uiState.localOnly
    val streaming = uiState.status is AssistantStatus.Streaming
    // While a question is edited, it and what follows it are out of sight: that is what sending replaces.
    val editing = uiState.editing
    val turns = if (editing == null) uiState.turns else uiState.turns.take(editing)
    // «Again» stands under the last turn unless the error surface below already offers it.
    val offerAgain = canAsk && editing == null && when (val status = uiState.status) {
        AssistantStatus.Idle -> true
        AssistantStatus.Streaming -> false
        is AssistantStatus.Error -> !status.retryable
    }
    val list = rememberLazyListState()

    // The list is laid out from its end, so a growing reply stays in view by itself. Only asking goes to the end: a reply
    // that finishes must not take the user away from what they are reading.
    LaunchedEffect(streaming) { if (streaming) list.scrollToItem(0) }

    val composer = remember { FocusRequester() }
    LaunchedEffect(editing) { if (editing != null && canAsk) composer.requestFocus() }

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
                if (editing == null) ChatEnd(uiState, canAsk = canAsk, onAnswerAgain = onAnswerAgain, onOpenProvider = onOpenProvider)
            }
            val last = turns.lastIndex
            itemsIndexed(turns.asReversed(), key = { index, _ -> last - index }) { index, turn ->
                Turn(
                    turn,
                    memory = uiState.memory,
                    onAnswerAgain = onAnswerAgain.takeIf { index == 0 && offerAgain },
                    onEdit = { onEdit(last - index) }.takeIf { turn.role == AiRole.USER && canAsk && !streaming && editing == null },
                )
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
                if (editing != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SidrText(sidrString(R.string.assistant_editing), SidrTextRole.SYSTEM, Modifier.weight(1f))
                        SidrTerminalAction(sidrString(R.string.assistant_cancel), onClick = onCancelEdit)
                    }
                }
                when (uiState.voice) {
                    VoiceState.NOTHING_HEARD -> SidrText(sidrString(R.string.assistant_voice_nothing_heard), SidrTextRole.SYSTEM)
                    VoiceState.FAILED -> SidrText(sidrString(R.string.assistant_voice_failed), SidrTextRole.SYSTEM)
                    VoiceState.HIDDEN, VoiceState.READY, VoiceState.LISTENING -> Unit
                }
                SidrAssistantComposer(
                    value = draft,
                    onValueChange = onDraftChange,
                    onSend = {
                        onSend()
                        focusManager.clearFocus()
                    },
                    sending = streaming,
                    onStop = onStop,
                    onVoice = onVoice.takeIf { uiState.voice != VoiceState.HIDDEN },
                    listening = uiState.voice == VoiceState.LISTENING,
                    modifier = Modifier
                        .focusRequester(composer)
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
        if (uiState.reply.isNotEmpty()) Markdown(uiState.reply)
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

/** A question stands in a bubble at the end side, as it was typed; a reply is Markdown. Both can be selected. */
@Composable
private fun Turn(turn: ChatTurn, memory: ChatMemory?, onAnswerAgain: (() -> Unit)?, onEdit: (() -> Unit)?) {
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
            when (remember(turn.text, memory) { memory?.outcome(turn.text) }) {
                // The words themselves: everything after the request is the fact, and the user sees what goes to every chat.
                RememberOutcome.KEPT -> sidrString(R.string.assistant_remembered, RememberRequest.factIn(turn.text).orEmpty())
                RememberOutcome.OFF -> sidrString(R.string.assistant_not_remembered_off)
                RememberOutcome.TOO_LONG -> sidrString(R.string.assistant_not_remembered_long)
                RememberOutcome.FULL -> sidrString(R.string.assistant_not_remembered_full)
                null -> null
            }?.let { SidrText(it, SidrTextRole.PROVENANCE) }
        } else if (turn.text.isNotBlank()) {
            SelectionContainer { Markdown(turn.text) }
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
            if (onEdit != null) SidrTerminalAction(text = sidrString(R.string.assistant_edit), onClick = onEdit)
            if (onAnswerAgain != null) {
                SidrTerminalAction(text = sidrString(R.string.assistant_again), onClick = onAnswerAgain)
            }
        }
    }
}

/** The kept chats, newest first, and their search. Each opens, can be named, and can be deleted after one question. */
@Composable
internal fun ChatList(
    chats: List<Chat>?,
    search: String,
    onSearch: (String) -> Unit,
    onOpen: (ChatId) -> Unit,
    onRename: (ChatId, String) -> Unit,
    onDelete: (ChatId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var deleting by remember { mutableStateOf<Chat?>(null) }
    var renaming by remember { mutableStateOf<ChatId?>(null) }
    Column(modifier = modifier.imePadding()) {
        if (chats != null) {
            LineField(
                value = search,
                onValueChange = onSearch,
                label = sidrString(R.string.assistant_search_chats),
                imeAction = ImeAction.Search,
                onImeAction = {},
                modifier = Modifier.padding(vertical = Spacing.sm),
            ) {
                if (search.isNotEmpty()) {
                    SidrIconButton(
                        icon = Icons.Filled.Clear,
                        contentDescription = sidrString(R.string.assistant_search_clear),
                        onClick = { onSearch("") },
                    )
                }
            }
        }
        if (chats != null && chats.isEmpty()) {
            val message = if (search.isEmpty()) R.string.assistant_chats_empty else R.string.assistant_chats_not_found
            EmptyState(message = sidrString(message), modifier = Modifier.weight(1f))
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(chats.orEmpty(), key = { it.id.value }) { chat ->
                    if (chat.id == renaming) {
                        ChatNameField(
                            title = chat.title,
                            onSave = {
                                onRename(chat.id, it)
                                renaming = null
                            },
                            onCancel = { renaming = null },
                        )
                    } else Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            SidrNavigationRow(title = chat.title, onClick = { onOpen(chat.id) })
                        }
                        SidrIconButton(
                            icon = Icons.Filled.Edit,
                            contentDescription = sidrString(R.string.assistant_rename_chat, chat.title),
                            onClick = { renaming = chat.id },
                        )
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

/** The chat's name in place of its row, ready to be typed over. */
@Composable
private fun ChatNameField(title: String, onSave: (String) -> Unit, onCancel: () -> Unit) {
    var name by remember { mutableStateOf(title) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val save = { if (name.isNotBlank()) onSave(name) }
    BackHandler(onBack = onCancel)
    LineField(
        value = name,
        onValueChange = { name = it },
        label = sidrString(R.string.assistant_chat_name),
        imeAction = ImeAction.Done,
        onImeAction = save,
        modifier = Modifier.focusRequester(focus).padding(vertical = Spacing.xs),
    ) {
        SidrIconButton(icon = Icons.Filled.Check, contentDescription = sidrString(R.string.assistant_save), onClick = save)
        SidrIconButton(icon = Icons.Filled.Close, contentDescription = sidrString(R.string.assistant_cancel), onClick = onCancel)
    }
}

/** One line of text in a surface, with [label] while it is empty and its [actions] at the end. */
@Composable
private fun LineField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit,
) {
    // A name to be typed over is entered at its end.
    var edited by remember { mutableStateOf(TextFieldValue()) }
    val field = if (edited.text == value) edited else TextFieldValue(value, TextRange(value.length))
    var reported by remember(value) { mutableStateOf(value) }
    SidrSurface(tone = SidrSurfaceTone.SURFACE, shape = SidrShapes.medium, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.heightIn(min = LINE_FIELD_HEIGHT).padding(start = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) SidrText(label, SidrTextRole.HUMAN_BODY, color = SidrTheme.colors.faint)
                BasicTextField(
                    value = field,
                    onValueChange = {
                        edited = it
                        if (it.text != reported) {
                            reported = it.text
                            onValueChange(it.text)
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = SidrTheme.colors.text),
                    cursorBrush = SolidColor(SidrTheme.colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = imeAction),
                    keyboardActions = KeyboardActions { onImeAction() },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
                )
            }
            actions()
        }
    }
}

private val LINE_FIELD_HEIGHT = 48.dp
