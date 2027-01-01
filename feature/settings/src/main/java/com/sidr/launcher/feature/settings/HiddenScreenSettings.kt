package com.sidr.launcher.feature.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sidr.launcher.core.ui.component.SidrDestructiveButton
import com.sidr.launcher.core.ui.component.SidrIconButton
import com.sidr.launcher.core.ui.component.SidrPrimaryButton
import com.sidr.launcher.core.ui.component.SidrScaffold
import com.sidr.launcher.core.ui.component.SidrSecondaryButton
import com.sidr.launcher.core.ui.component.SidrTopBar
import com.sidr.launcher.core.ui.i18n.sidrString
import com.sidr.launcher.core.ui.primitive.SidrText
import com.sidr.launcher.core.ui.primitive.SidrTextRole
import com.sidr.launcher.core.ui.theme.SidrTheme
import com.sidr.launcher.core.ui.theme.Spacing
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenOutcome
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenRights
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import com.sidr.launcher.domain.hiddenscreen.WorkStage

@Composable
fun HiddenScreenSettings(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HiddenScreenViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HiddenScreenContent(
        state = state,
        onBack = onBack,
        onEnable = viewModel::enable,
        onCheck = viewModel::check,
        onShow = viewModel::show,
        onStop = viewModel::stop,
        onRevoke = viewModel::revoke,
        modifier = modifier,
    )
}

/** What the hidden screen is, what it can and cannot do, and the rights for it: given, tried and taken back here. */
@Composable
internal fun HiddenScreenContent(
    state: HiddenScreenState,
    onBack: () -> Unit,
    onEnable: () -> Unit,
    onCheck: () -> Unit,
    onShow: () -> Unit,
    onStop: () -> Unit,
    onRevoke: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // The code is typed into the notification, and the work is stopped from it: without notifications neither begins.
    var notificationsOff by rememberSaveable { mutableStateOf(false) }
    val askForNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsOff = !granted
        if (granted) onEnable()
    }
    val enable = {
        notificationsOff = false
        when {
            context.canNotify() -> onEnable()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> askForNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> notificationsOff = true
        }
    }
    val check = {
        notificationsOff = !context.canNotify()
        if (!notificationsOff) onCheck()
    }

    SidrScaffold(
        modifier = modifier,
        topBar = {
            SidrTopBar(
                title = sidrString(R.string.settings_hidden_screen_title),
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
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        ) {
            val rights = state.rights ?: return@Column
            val now = state.activity
            val wide = Modifier.fillMaxWidth()
            if (now == null) SidrText(sidrString(rights.line()), SidrTextRole.HUMAN_BODY)
            if (now is HiddenScreenActivity.Working) {
                SidrText(sidrString(R.string.settings_hidden_screen_working, context.appName(now.packageName)), SidrTextRole.HUMAN_BODY)
            }
            state.line()?.let { SidrText(sidrString(it), SidrTextRole.PROVENANCE) }
            if (notificationsOff) {
                SidrText(sidrString(R.string.settings_hidden_screen_notifications_off), SidrTextRole.PROVENANCE, color = SidrTheme.colors.danger)
            }

            val waiting = now == HiddenScreenActivity.WaitingForCodeWindow || now == HiddenScreenActivity.WaitingForCode
            if (waiting || state.outcome == HiddenScreenOutcome.USB_DEBUGGING_OFF) {
                SidrText(sidrString(R.string.settings_hidden_screen_steps), SidrTextRole.HUMAN_BODY)
                SidrText(sidrString(R.string.settings_hidden_screen_steps_hint), SidrTextRole.PROVENANCE)
                SidrPrimaryButton(sidrString(R.string.settings_hidden_screen_open_settings), { context.openDebugging() }, wide)
            }
            if (now is HiddenScreenActivity.Working && now.stage == WorkStage.OPEN) {
                SidrPrimaryButton(sidrString(R.string.settings_hidden_screen_show), onShow, wide)
            }
            when {
                now == HiddenScreenActivity.Revoking || rights == HiddenScreenRights.UNSUPPORTED -> Unit
                now != null -> SidrSecondaryButton(sidrString(R.string.settings_hidden_screen_stop), onStop, wide)
                rights == HiddenScreenRights.OFF || rights == HiddenScreenRights.PERMISSION_LEFT ->
                    SidrPrimaryButton(sidrString(R.string.settings_hidden_screen_enable), enable, wide)
                else -> {
                    SidrPrimaryButton(sidrString(R.string.settings_hidden_screen_check), check, wide)
                    SidrDestructiveButton(sidrString(R.string.settings_hidden_screen_revoke), onRevoke, wide)
                }
            }

            listOf(
                R.string.settings_hidden_screen_about,
                R.string.settings_hidden_screen_can,
                R.string.settings_hidden_screen_cannot,
                R.string.settings_hidden_screen_permission,
                R.string.settings_hidden_screen_keys,
            ).forEach { SidrText(sidrString(it), SidrTextRole.HUMAN_BODY) }
        }
    }
}

private fun Context.canNotify(): Boolean = NotificationManagerCompat.from(this).areNotificationsEnabled()

/** The phone's developer options, with the line for wireless debugging lit up where the phone can do that. */
private fun Context.openDebugging() {
    val line = Bundle().apply { putString(":settings:fragment_args_key", "toggle_adb_wireless") }
    try {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).putExtras(line).putExtra(":settings:show_fragment_args", line),
        )
    } catch (_: ActivityNotFoundException) {
        // The steps on the screen name the same place.
    }
}
