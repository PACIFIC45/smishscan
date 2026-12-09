package smishscan.ui

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import smishscan.R

object Notifier {
    private const val CHANNEL = "warnings"

    fun warn(c: Context, f: Flagged) {
        val manager = c.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, c.getString(R.string.notification_channel), NotificationManager.IMPORTANCE_HIGH)
        )
        val open = PendingIntent.getActivity(
            c, f.id.toInt(),
            Intent(c, WarningActivity::class.java).putExtra("id", f.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val title = c.getString(R.string.notification_title, f.sender)
        val rules = f.matches.joinToString("\n") { Scanner.describe(it) }
        manager.notify(
            f.id.toInt(),
            Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_smishscan)
                .setColor(c.getColor(R.color.notification_accent))
                .setContentTitle(title)
                .setContentText(rules)
                .setStyle(Notification.BigTextStyle().setBigContentTitle(title).bigText(rules))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        )
    }
}
