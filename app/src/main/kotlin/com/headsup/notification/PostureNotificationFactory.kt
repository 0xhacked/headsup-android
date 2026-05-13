package com.headsup.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.headsup.MainActivity
import com.headsup.R
import com.headsup.data.PostureSettings
import com.headsup.posture.Position
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PostureNotificationFactory @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    init {
        ensureChannel()
    }

    fun build(active: Boolean, position: Position, settings: PostureSettings?): Notification {
        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            pendingIntentFlags(),
        )

        val (titleRes, textRes) = titleAndText(active, position)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(titleRes))
            .setContentText(context.getString(textRes))
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openApp)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)

        builder.addAction(
            R.drawable.ic_notification,
            context.getString(
                if (active) R.string.notification_action_pause else R.string.notification_action_resume
            ),
            broadcastAction(
                if (active) PostureActionReceiver.ACTION_PAUSE else PostureActionReceiver.ACTION_RESUME
            ),
        )
        settings?.let { s ->
            builder.addAction(
                R.drawable.ic_notification,
                context.getString(
                    if (s.soundEnabled) R.string.notification_action_sound_off else R.string.notification_action_sound_on
                ),
                broadcastAction(
                    if (s.soundEnabled) PostureActionReceiver.ACTION_SOUND_OFF else PostureActionReceiver.ACTION_SOUND_ON
                ),
            )
            builder.addAction(
                R.drawable.ic_notification,
                context.getString(
                    if (s.vibrationEnabled) R.string.notification_action_vibrate_off else R.string.notification_action_vibrate_on
                ),
                broadcastAction(
                    if (s.vibrationEnabled) PostureActionReceiver.ACTION_VIBRATE_OFF else PostureActionReceiver.ACTION_VIBRATE_ON
                ),
            )
        }
        return builder.build()
    }

    fun notifyOngoing(id: Int, notification: Notification) {
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    private fun titleAndText(active: Boolean, position: Position): Pair<Int, Int> = when {
        !active -> R.string.notification_title_paused to R.string.notification_text_correct
        position == Position.INCORRECT -> R.string.notification_title_active to R.string.notification_text_incorrect
        else -> R.string.notification_title_active to R.string.notification_text_correct
    }

    private fun broadcastAction(action: String): PendingIntent {
        val intent = Intent(context, PostureActionReceiver::class.java).setAction(action)
        return PendingIntent.getBroadcast(context, action.hashCode(), intent, pendingIntentFlags())
    }

    private fun pendingIntentFlags(): Int =
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "heads_up_monitor"
    }
}
