package com.sidr.launcher.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sidr.launcher.core.ui.component.EmptyState
import com.sidr.launcher.core.ui.component.SidrActionGate
import com.sidr.launcher.core.ui.component.SidrActionGateType
import com.sidr.launcher.core.ui.component.SidrIconButton
import com.sidr.launcher.core.ui.component.SidrScaffold
import com.sidr.launcher.core.ui.component.SidrSectionHeader
import com.sidr.launcher.core.ui.component.SidrTerminalAction
import com.sidr.launcher.core.ui.component.SidrToggleRow
import com.sidr.launcher.core.ui.component.SidrTopBar
import com.sidr.launcher.core.ui.i18n.sidrString
import com.sidr.launcher.core.ui.primitive.SidrSurface
import com.sidr.launcher.core.ui.primitive.SidrSurfaceTone
import com.sidr.launcher.core.ui.primitive.SidrText
import com.sidr.launcher.core.ui.primitive.SidrTextRole
import com.sidr.launcher.core.ui.theme.SidrShapes
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.core.ui.theme.Spacing
import com.sidr.launcher.domain.memory.chat.ChatMemory
import com.sidr.launcher.domain.memory.chat.Fact
import com.sidr.launcher.domain.memory.chat.FactId

@Composable
fun ChatMemoryScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatMemoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ChatMemoryContent(
        uiState = uiState,
        onBack = onBack,
        onTurn = viewModel::turn,
        onInstruct = viewModel::instruct,
        onCorrect = viewModel::correct,
        onForget = viewModel::forget,
        modifier = modifier,
    )
}

/** What the assistant knows in every chat (`DOC-AML-5`): all of it is here, and all of it can be changed or deleted. */
@Composable
internal fun ChatMemoryContent(
    uiState: ChatMemoryUiState,
    onBack: () -> Unit,
    onTurn: (Boolean) -> Unit,
    onInstruct: (String) -> Unit,
    onCorrect: (FactId, String) -> Unit,
    onForget: (FactId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }
    BackHandler(enabled = editing != null || deleting != null) {
        editing = null
        deleting = null
    }
    SidrScaffold(
        modifier = modifier,
        topBar = {
            SidrTopBar(
                title = sidrString(R.string.settings_chat_memory_title),
                navigationIcon = {
                    SidrIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = sidrString(R.string.settings_back),
                        onClick = onBack,
                    )
                },
            )
        },
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).imePadding(),
            contentPadding = PaddingValues(vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            if (uiState.failed) {
                item(key = "failed") {
                    SidrText(
                        text = sidrString(R.string.settings_chat_memory_failed),
                        role = SidrTextRole.PROVENANCE,
                        color = SidrTheme.colors.danger,
                        modifier = Modifier.padding(horizontal = Spacing.lg),
                    )
                }
            }
            val memory = uiState.memory ?: return@LazyColumn
            item(key = "on") {
                SidrToggleRow(
                    title = sidrString(R.string.settings_chat_memory_on),
                    checked = memory.on,
                    onCheckedChange = onTurn,
                    description = sidrString(R.string.settings_chat_memory_on_description),
                )
            }
            item(key = "instructions") {
                SidrSectionHeader(text = sidrString(R.string.settings_chat_memory_instructions))
                TextEditor(
                    saved = memory.instructions,
                    label = sidrString(R.string.settings_chat_memory_instructions_hint),
                    limit = ChatMemory.MAX_INSTRUCTIONS_CHARS,
                    canBeEmpty = true,
                    onSave = onInstruct,
                )
            }
            item(key = "facts") {
                SidrSectionHeader(text = sidrString(R.string.settings_chat_memory_facts))
                if (memory.facts.size >= ChatMemory.MAX_FACTS) {
                    SidrText(
                        text = sidrString(R.string.settings_chat_memory_full),
                        role = SidrTextRole.PROVENANCE,
                        color = SidrTheme.colors.caution,
                        modifier = Modifier.padding(horizontal = Spacing.lg),
                    )
                }
                if (memory.facts.isEmpty()) {
                    EmptyState(message = sidrString(R.string.settings_chat_memory_empty), modifier = Modifier.fillMaxWidth())
                }
            }
            items(memory.facts, key = { it.id.value }) { fact ->
                when (fact.id.value) {
                    editing -> TextEditor(
                        saved = fact.text,
                        label = sidrString(R.string.settings_chat_memory_edit, fact.text),
                        limit = ChatMemory.MAX_FACT_CHARS,
                        canBeEmpty = false,
                        onSave = {
                            onCorrect(fact.id, it)
                            editing = null
                        },
                        onCancel = { editing = null },
                    )
                    deleting -> SidrActionGate(
                        type = SidrActionGateType.Destructive,
                        title = sidrString(R.string.settings_chat_memory_delete_title),
                        consequence = fact.text,
                        confirmLabel = sidrString(R.string.settings_chat_memory_delete_confirm),
                        onConfirm = {
                            onForget(fact.id)
                            deleting = null
                        },
                        onCancel = { deleting = null },
                        modifier = Modifier.padding(Spacing.md),
                    )
                    else -> FactRow(fact, onEdit = { editing = fact.id.value }, onDelete = { deleting = fact.id.value })
                }
            }
        }
    }
}

@Composable
private fun FactRow(fact: Fact, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(modifier = Modifier.padding(start = Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
        SidrText(fact.text, SidrTextRole.HUMAN_BODY, Modifier.weight(1f))
        SidrIconButton(
            icon = Icons.Filled.Edit,
            contentDescription = sidrString(R.string.settings_chat_memory_edit, fact.text),
            onClick = onEdit,
        )
        SidrIconButton(
            icon = Icons.Filled.Delete,
            contentDescription = sidrString(R.string.settings_chat_memory_delete, fact.text),
            onClick = onDelete,
        )
    }
}

/** The text in [saved], to be typed over: nothing changes until it is saved, and past [limit] it cannot be. */
@Composable
private fun TextEditor(
    saved: String,
    label: String,
    limit: Int,
    canBeEmpty: Boolean,
    onSave: (String) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    var text by rememberSaveable(saved) { mutableStateOf(saved) }
    val length = text.trim().length
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg)) {
        SidrSurface(tone = SidrSurfaceTone.SURFACE, shape = SidrShapes.medium, modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.padding(Spacing.md)) {
                if (text.isEmpty()) SidrText(label, SidrTextRole.HUMAN_BODY, color = SidrTheme.colors.faint)
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = SidrTheme.colors.text),
                    cursorBrush = SolidColor(SidrTheme.colors.accent),
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
                )
            }
        }
        if (length > limit) {
            SidrText(
                text = sidrString(R.string.settings_chat_memory_too_long, length, limit),
                role = SidrTextRole.PROVENANCE,
                color = SidrTheme.colors.danger,
            )
        }
        Row {
            if (text != saved && length <= limit && (canBeEmpty || length > 0)) {
                SidrTerminalAction(text = sidrString(R.string.settings_chat_memory_save), onClick = { onSave(text) })
            }
            if (onCancel != null) SidrTerminalAction(text = sidrString(R.string.settings_chat_memory_cancel), onClick = onCancel)
        }
    }
}
