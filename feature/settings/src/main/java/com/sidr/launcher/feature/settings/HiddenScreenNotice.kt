package com.sidr.launcher.feature.settings

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.PendingIntentCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenActivity
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import com.sidr.launcher.domain.hiddenscreen.WorkStage
import com.sidr.launcher.core.ui.R as UiR

/** What the person sees and can do while they are in another app. It makes a sound only where they are needed, or at the end. */
internal fun hiddenScreenNotice(context: Context, state: HiddenScreenState): Notification {
    val words = ContextCompat.getContextForLanguage(context)
    val now = state.activity
    val title = if (now is HiddenScreenActivity.Working) {
        words.getString(R.string.settings_hidden_screen_working, context.appName(now.packageName))
    } else {
        words.getString(R.string.settings_hidden_screen_title)
    }
    val text = state.line()?.let(words::getString)
    val sidr = context.packageManager.getLaunchIntentForPackage(context.packageName)

    return NotificationCompat.Builder(context, HiddenScreenService.CHANNEL)
        .setSmallIcon(UiR.drawable.ic_assistant_24)
        .setContentTitle(title)
        .setContentText(text)
        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
        .setContentIntent(sidr?.let { PendingIntentCompat.getActivity(context, 0, it, PendingIntent.FLAG_UPDATE_CURRENT, false) })
        .setAutoCancel(true)
        .setOngoing(now != null)
        .setSilent(now != null && now != HiddenScreenActivity.WaitingForCode && state.outcome == null)
        .apply {
            if (now == HiddenScreenActivity.WaitingForCode) {
                val field = RemoteInput.Builder(HiddenScreenService.CODE)
                    .setLabel(words.getString(R.string.settings_hidden_screen_code_hint)).build()
                val enter = words.getString(R.string.settings_hidden_screen_enter_code)
                addAction(NotificationCompat.Action.Builder(0, enter, toService(context, HiddenScreenService.CODE)).addRemoteInput(field).build())
            }
            if (now is HiddenScreenActivity.Working && now.stage == WorkStage.OPEN) {
                addAction(0, words.getString(R.string.settings_hidden_screen_show), toService(context, HiddenScreenService.SHOW))
            }
            if (now != null) addAction(0, words.getString(R.string.settings_hidden_screen_stop), toService(context, HiddenScreenService.STOP))
        }
        .build()
}

/** Only the code's intent can be filled in by the system; it names this service, so nobody else can receive it. */
private fun toService(context: Context, action: String): PendingIntent? = PendingIntentCompat.getService(
    context, 0, Intent(context, HiddenScreenService::class.java).setAction(action), PendingIntent.FLAG_UPDATE_CURRENT,
    action == HiddenScreenService.CODE,
)
