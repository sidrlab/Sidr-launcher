package com.sidr.launcher.feature.assistant

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sidr.launcher.core.ui.component.SidrIconButton
import com.sidr.launcher.core.ui.component.SidrPrimaryButton
import com.sidr.launcher.core.ui.component.SidrPrivacyNotice
import com.sidr.launcher.core.ui.component.SidrScaffold
import com.sidr.launcher.core.ui.component.SidrSectionHeader
import com.sidr.launcher.core.ui.component.SidrTopBar
import com.sidr.launcher.core.ui.i18n.sidrString
import com.sidr.launcher.core.ui.primitive.SidrProvenanceLine
import com.sidr.launcher.core.ui.primitive.SidrSurface
import com.sidr.launcher.core.ui.primitive.SidrSurfaceTone
import com.sidr.launcher.core.ui.primitive.SidrText
import com.sidr.launcher.core.ui.primitive.SidrTextRole
import com.sidr.launcher.core.ui.theme.SidrShapes
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.core.ui.theme.Spacing
import com.sidr.launcher.domain.chat.ChatId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The assistant: one chat, and the list of chats in its place while [showChats]. Pure render, no business logic: every callback
 * goes straight to [AssistantViewModel].
 *
 * The provider form lives on the separate [AssistantProviderScreen]. In local-only mode the only control is the way to
 * Settings (owner, 2026-12-27: no explaining text).
 *
 * [question] and [sendQuestion] come from the route, which is restored with the process, and what became of them is restored
 * too: it is offered for sending once, and returns to the composer until it was sent or edited. So is the chat that was open.
 */
@Composable
fun AssistantScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier,
    question: String? = null,
    sendQuestion: Boolean = false,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var mayCome by rememberSaveable { mutableStateOf(true) }
    var maySend by rememberSaveable { mutableStateOf(sendQuestion) }
    var showChats by rememberSaveable { mutableStateOf(false) }
    var open by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.enter(question.takeIf { mayCome }, maySend, open?.let(::ChatId))
        maySend = false
        snapshotFlow { viewModel.draft }.first { it != question }
        mayCome = false
    }
    // After the effect above, which reads the restored one.
    LaunchedEffect(viewModel) { snapshotFlow { uiState.chat }.collect { open = it?.value } }
    // The microphone never stays on behind another screen.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.stopListening() }

    val context = LocalContext.current
    val onVoice = {
        val granted = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) viewModel.toggleVoice() else viewModel.askForMicrophone()
    }
    val closeChats = {
        showChats = false
        viewModel.searchChats("")
    }
    BackHandler(enabled = uiState.editing != null) { viewModel.cancelEdit() }
    BackHandler(enabled = showChats) { closeChats() }

    AssistantShell(
        title = sidrString(if (showChats) R.string.assistant_chats else R.string.assistant_title),
        onBack = { if (showChats) closeChats() else viewModel.navigateBack() },
        modifier = modifier,
        actions = {
            if (!showChats) {
                SidrIconButton(
                    icon = Icons.Filled.Menu,
                    contentDescription = sidrString(R.string.assistant_chats),
                    onClick = {
                        viewModel.stopListening()
                        showChats = true
                    },
                )
            }
            SidrIconButton(
                icon = Icons.Filled.Add,
                contentDescription = sidrString(R.string.assistant_new_chat),
                onClick = {
                    viewModel.newChat()
                    closeChats()
                },
            )
        },
    ) { contentModifier ->
        if (showChats) {
            ChatList(
                chats = uiState.chats,
                search = viewModel.search,
                onSearch = viewModel::searchChats,
                onOpen = {
                    viewModel.openChat(it)
                    closeChats()
                },
                onRename = viewModel::renameChat,
                onDelete = viewModel::deleteChat,
                modifier = contentModifier,
            )
        } else {
            AssistantContent(
                uiState = uiState,
                draft = viewModel.draft,
                onDraftChange = viewModel::type,
                onSend = viewModel::send,
                onStop = viewModel::stop,
                onAnswerAgain = viewModel::answerAgain,
                onEdit = viewModel::edit,
                onCancelEdit = viewModel::cancelEdit,
                onVoice = onVoice,
                onOpenProvider = viewModel::openProviderSettings,
                onOpenSettings = viewModel::openSettings,
                modifier = contentModifier,
            )
        }
    }
}

/**
 * Dedicated AI-provider setup surface (base URL / model / API key). This is the single place the
 * key-bearing provider form lives; it is reached from Settings → "AI provider settings" and is kept
 * entirely separate from the [AssistantScreen] chat so the two never overlap.
 */
@Composable
fun AssistantProviderScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AssistantShell(
        title = sidrString(R.string.assistant_provider_title),
        onBack = viewModel::navigateBack,
        modifier = modifier,
    ) { contentModifier ->
        Column(
            // `imePadding()` lifts the scroll area above the soft keyboard so the key field is not
            // hidden under it. Effective here: the Activity is edge-to-edge
            // (`setDecorFitsSystemWindows(false)`), so the window is not resized and the IME inset
            // reaches Compose, and `SidrScaffold`'s inner padding is M3's default systemBars ∪
            // displayCutout (no IME), so the IME inset is not counted twice. The navigation-bar inset
            // IS counted twice while the keyboard is open: `AssistantShell` applies `padding(inner)`
            // (bottom = the nav bar), M3's Scaffold consumes no insets, and `imePadding()` adds the
            // whole IME inset, which already spans the nav bar — so a gap one nav bar tall sits
            // between Save and the keyboard. It hides nothing; `consumeWindowInsets` is deliberately
            // not added (the shell also hosts the chat composer).
            modifier = contentModifier
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(Spacing.lg))
            AssistantProviderPanel(
                form = uiState.form,
                onSave = viewModel::saveProvider,
            )
            Spacer(modifier = Modifier.height(Spacing.lg))
        }
    }
}

// ── Shell ────────────────────────────────────────────────────────────────────────────────────────

/**
 * Shared SIDR chrome for both assistant surfaces: top bar with a labelled back action, and the
 * horizontal gutter every DS-3 surface uses. The child receives the already-padded modifier so no
 * caller re-derives insets.
 */
@Composable
private fun AssistantShell(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (Modifier) -> Unit,
) {
    SidrScaffold(
        modifier = modifier,
        topBar = {
            SidrTopBar(
                title = title,
                navigationIcon = {
                    SidrIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = sidrString(R.string.assistant_back),
                        onClick = onBack,
                    )
                },
                actions = actions,
            )
        },
    ) { inner ->
        content(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(horizontal = Spacing.lg),
        )
    }
}

// ── Provenance ───────────────────────────────────────────────────────────────────────────────────

/**
 * The always-visible provenance line, pinned directly above the composer so cloud use is legible at
 * the moment of sending (spec §6). Host + model + key presence only — never the raw base URL and
 * never the key itself.
 */
@Composable
internal fun AssistantStatusLine(
    form: ProviderFormState,
    modifier: Modifier = Modifier,
) {
    SidrProvenanceLine(
        source = sidrString(R.string.assistant_provenance_cloud),
        details = providerProvenanceDetails(
            providerProvenance(
                baseUrl = form.baseUrl,
                modelId = form.modelId,
                keySet = form.keySet,
            ),
        ),
        modifier = modifier.padding(vertical = Spacing.sm),
    )
}

/**
 * Renders the pure [ProviderProvenance] value as `SidrProvenanceLine` details.
 *
 * The host slot falls back to the locked `assistant_provider_unknown_host` sentinel — never the raw
 * `baseUrl` — so a malformed URL cannot put its scheme on screen or into TalkBack. These tokens are
 * spec §7.1 machine vocabulary (`translatable="false"`); `SidrProvenanceLine` upper-cases them with
 * `Locale.ROOT`, so nothing here folds case itself.
 */
@Composable
@ReadOnlyComposable
private fun providerProvenanceDetails(provenance: ProviderProvenance): List<String> {
    val host = provenance.host ?: sidrString(R.string.assistant_provider_unknown_host)
    val keyPresence = if (provenance.keySet) {
        sidrString(R.string.assistant_provenance_key_in_keystore)
    } else {
        sidrString(R.string.assistant_provenance_no_key_set)
    }
    return listOfNotNull(host, provenance.modelId, keyPresence)
}

/**
 * The honest provenance for every not-yet-configured state: nothing has left the device, so the line
 * must not say `CLOUD`. Shared by the no-provider panel and the empty provider form (fixed on-device
 * during DS-10, when the empty form claimed `CLOUD · (UNKNOWN HOST)`).
 */
@Composable
private fun LocalOnlyProvenanceLine(modifier: Modifier = Modifier) {
    SidrProvenanceLine(
        source = sidrString(R.string.assistant_provenance_local_only),
        details = listOf(sidrString(R.string.assistant_provenance_no_provider)),
        modifier = modifier,
    )
}

/** Unconfigured state: disclose that nothing leaves the device yet, then point at the setup surface. */
@Composable
internal fun AssistantNoProviderPanel(
    onOpenProvider: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SidrPrivacyNotice(
            title = sidrString(R.string.assistant_no_provider_title),
            body = sidrString(R.string.assistant_no_provider_body),
            provenance = { LocalOnlyProvenanceLine() },
        )
        SidrPrimaryButton(
            text = sidrString(R.string.assistant_open_provider_settings),
            onClick = onOpenProvider,
        )
    }
}

// ── Provider panel ───────────────────────────────────────────────────────────────────────────────

/**
 * Provider-settings panel. Fields: base URL, model (free-text), API key (masked, password
 * semantics).
 *
 * The key is never pre-filled — only a "key set" indicator is derived from [ProviderFormState.keySet].
 * The key value goes straight to `SecureSecretStore` via [onSave] and never touches state, the
 * provenance line, or a log.
 */
@Composable
internal fun AssistantProviderPanel(
    form: ProviderFormState,
    onSave: (baseUrl: String, model: String, apiKey: String) -> Unit,
    modifier: Modifier = Modifier,
    keyFieldRequester: BringIntoViewRequester = remember { BringIntoViewRequester() },
    onKeyFieldFocused: () -> Unit = rememberBringIntoView(keyFieldRequester),
) {
    var baseUrl by remember(form.baseUrl) { mutableStateOf(form.baseUrl) }
    var model by remember(form.modelId) { mutableStateOf(form.modelId) }
    // Never seeded from `form` — the key is write-only from this screen's point of view.
    var apiKey by remember { mutableStateOf("") }
    val colors = SidrTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        // Never claim "CLOUD" before a provider exists — an empty form is still local-only.
        if (form.baseUrl.isNotBlank()) AssistantStatusLine(form) else LocalOnlyProvenanceLine()

        ProviderField(
            label = sidrString(R.string.assistant_field_base_url),
            value = baseUrl,
            onValueChange = { baseUrl = it },
            placeholder = sidrString(R.string.assistant_placeholder_base_url),
        )
        ProviderField(
            label = sidrString(R.string.assistant_field_model),
            value = model,
            onValueChange = { model = it },
            placeholder = sidrString(R.string.assistant_placeholder_model),
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            ProviderField(
                label = sidrString(R.string.assistant_field_api_key),
                value = apiKey,
                onValueChange = { apiKey = it },
                placeholder = sidrString(R.string.assistant_placeholder_api_key),
                visualTransformation = PasswordVisualTransformation(),
                isPassword = true,
                modifier = Modifier.bringIntoViewRequester(keyFieldRequester),
                onFocused = onKeyFieldFocused,
            )
            if (form.keySet) {
                SidrText(
                    text = sidrString(R.string.assistant_key_set_note),
                    role = SidrTextRole.PROVENANCE,
                )
            }
            form.saveError?.let { saveError ->
                SidrText(
                    text = sidrString(saveError.messageRes()),
                    role = SidrTextRole.PROVENANCE,
                    color = colors.danger,
                )
            }
        }

        SidrPrimaryButton(
            text = sidrString(R.string.assistant_save),
            onClick = { onSave(baseUrl, model, apiKey) },
            modifier = Modifier.fillMaxWidth(),
            enabled = baseUrl.isNotBlank() && model.isNotBlank(),
        )
    }
}

/**
 * The default focus reaction of the key field: ask [requester] to scroll the field into view, so a
 * soft keyboard that has just opened does not leave it under the IME. Kept out of the panel body so
 * a test can replace the reaction ([AssistantProviderPanel]'s `onKeyFieldFocused`) —
 * [BringIntoViewRequester] is a sealed interface and cannot be faked.
 */
@Composable
private fun rememberBringIntoView(requester: BringIntoViewRequester): () -> Unit {
    val scope = rememberCoroutineScope()
    return remember(requester, scope) { { scope.launch { requester.bringIntoView() } ; Unit } }
}

/**
 * Local labeled-field composition for the provider form: a [SidrSectionHeader] label over a
 * [SidrSurface]-wrapped mono [BasicTextField], matching the idiom used by the App Drawer's
 * `DrawerSearchField` and the assistant composer. Feature-local — not promoted to `core/ui` since no
 * other caller needs a labeled field yet.
 *
 * [isPassword] adds Compose password semantics on top of the visual mask so TalkBack treats the
 * field as secret rather than reading it back character by character (spec §8).
 */
@Composable
private fun ProviderField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isPassword: Boolean = false,
    onFocused: (() -> Unit)? = null,
) {
    val colors = SidrTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        SidrSectionHeader(text = label, modifier = Modifier.padding(horizontal = 0.dp))
        SidrSurface(
            tone = SidrSurfaceTone.SURFACE,
            shape = SidrShapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
            ) {
                if (value.isEmpty()) {
                    SidrText(
                        text = placeholder,
                        role = SidrTextRole.HUMAN_BODY,
                        color = colors.faint,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = LocalTextStyle.current.merge(
                        SidrTheme.textStyles.command.copy(color = colors.text),
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    visualTransformation = visualTransformation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.hasFocus) onFocused?.invoke() }
                        .semantics {
                            contentDescription = label
                            if (isPassword) password()
                        },
                )
            }
        }
    }
}
