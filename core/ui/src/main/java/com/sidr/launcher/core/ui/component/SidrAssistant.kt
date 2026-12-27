package com.sidr.launcher.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import com.sidr.launcher.core.ui.R
import com.sidr.launcher.core.ui.i18n.sidrString
import com.sidr.launcher.core.ui.primitive.SidrProgress
import com.sidr.launcher.core.ui.primitive.SidrSurface
import com.sidr.launcher.core.ui.primitive.SidrSurfaceTone
import com.sidr.launcher.core.ui.primitive.SidrText
import com.sidr.launcher.core.ui.primitive.SidrTextRole
import com.sidr.launcher.core.ui.theme.SidrShapes
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.core.ui.theme.Spacing

/**
 * DS-10 assistant controls (spec §4, §8). Two generic, presentation-only pieces the Assistant surface
 * is composed from — deliberately state-free so the feature keeps owning the prompt text (no
 * SavedStateHandle, no history) and every dispatch decision.
 *
 * Presentation-only: no domain/data/feature imports (enforced by `ControlsDependencyGuardTest`).
 */

/** Content descriptions for the composer's send affordance, one per reason it can be unavailable. */
@Composable
@ReadOnlyComposable
internal fun sendDescription(hasText: Boolean, sending: Boolean): String = when {
    sending -> sidrString(R.string.ui_assistant_send_busy)
    !hasText -> sidrString(R.string.ui_assistant_send_empty)
    else -> sidrString(R.string.ui_assistant_send_ready)
}

/**
 * The assistant composer (DS-10): one mono field, growing to [MAX_LINES], plus a send affordance inside a single
 * [SidrSurface], matching the App Drawer's search-field idiom (no card-inside-card).
 *
 * Send is dispatched from **both** the IME `Send` action and the button, and only when
 * [value] is non-blank and [sending] is false — the two paths share one guard so they can never
 * disagree. The composable never clears [value]; that stays the caller's decision.
 *
 * The send button's content description names *why* it is unavailable, so TalkBack announces the
 * disabled reason instead of a bare "disabled" (spec §8).
 *
 * @param sending true while a reply is streaming — blocks send without hiding the field.
 * @param onStop when given, the button stops the reply while [sending] instead of being disabled.
 * @param onVoice when given, a mic stands before the send button, except while [sending]; a tap starts and ends [listening].
 */
@Composable
fun SidrAssistantComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = sidrString(R.string.ui_assistant_composer_placeholder),
    sending: Boolean = false,
    onStop: (() -> Unit)? = null,
    onVoice: (() -> Unit)? = null,
    listening: Boolean = false,
) {
    val colors = SidrTheme.colors
    // Text that came from outside — dictated, or a question to be edited — leaves the cursor at its end.
    var edited by remember { mutableStateOf(TextFieldValue()) }
    val field = if (edited.text == value) edited else TextFieldValue(value, TextRange(value.length))
    // The keyboard reports the same text again when a word ends, after sending too: only a change is an edit.
    var reported by remember(value) { mutableStateOf(value) }
    val canSend = value.isNotBlank() && !sending

    SidrSurface(
        tone = SidrSurfaceTone.SURFACE,
        shape = SidrShapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    SidrText(text = placeholder, role = SidrTextRole.HUMAN_BODY, color = colors.faint)
                }
                BasicTextField(
                    value = field,
                    onValueChange = {
                        edited = it
                        if (it.text != reported) {
                            reported = it.text
                            onValueChange(it.text)
                        }
                    },
                    maxLines = MAX_LINES,
                    textStyle = LocalTextStyle.current.merge(
                        SidrTheme.textStyles.command.copy(color = colors.text),
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = placeholder },
                )
            }

            if (onVoice != null && !sending) {
                SidrIconButton(
                    painter = painterResource(R.drawable.ic_mic_24),
                    contentDescription = sidrString(
                        if (listening) R.string.ui_voice_input_listening_content_description else R.string.ui_voice_input_content_description,
                    ),
                    onClick = onVoice,
                    tint = if (listening) colors.accent else colors.dim,
                    modifier = if (listening) Modifier.background(colors.accent.copy(alpha = 0.15f), SidrShapes.small) else Modifier,
                )
            }
            if (sending && onStop != null) {
                SidrIconButton(
                    icon = StopIcon,
                    contentDescription = sidrString(R.string.ui_assistant_stop),
                    onClick = onStop,
                    tint = colors.accent,
                )
            } else {
                SidrIconButton(
                    icon = Icons.AutoMirrored.Filled.Send,
                    contentDescription = sendDescription(hasText = value.isNotBlank(), sending = sending),
                    onClick = { if (canSend) onSend() },
                    enabled = canSend,
                    tint = if (canSend) colors.accent else colors.faint,
                )
            }
        }
    }
}

private const val MAX_LINES = 6

/** A filled square: `material-icons-core` has no Stop. */
private val StopIcon: ImageVector by lazy {
    materialIcon(name = "Filled.Stop") {
        materialPath {
            moveTo(6f, 6f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(12f)
            horizontalLineTo(6f)
            close()
        }
    }
}

/**
 * Quiet streaming indicator (DS-10, spec §5 "streaming state is quiet"): one thin progress
 * line plus a short mono label.
 *
 * The label is the **only** live region on the surface and it carries a fixed string, so TalkBack
 * announces "replying" once per state change rather than re-reading on every streamed token
 * (spec §8: "streaming state announced without noisy repetition").
 */
@Composable
fun SidrStreamingIndicator(
    modifier: Modifier = Modifier,
    label: String = sidrString(R.string.ui_assistant_streaming_label),
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        SidrProgress(modifier = Modifier.fillMaxWidth())
        SidrText(text = label, role = SidrTextRole.SYSTEM)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF131415)
@Composable
private fun SidrAssistantPreview() {
    SidrTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            SidrAssistantComposer(value = "", onValueChange = {}, onSend = {})
            SidrAssistantComposer(value = "what is the weather", onValueChange = {}, onSend = {})
            SidrAssistantComposer(value = "streaming now", onValueChange = {}, onSend = {}, sending = true)
            SidrStreamingIndicator()
        }
    }
}
