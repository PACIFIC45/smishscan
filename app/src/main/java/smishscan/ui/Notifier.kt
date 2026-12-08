package smishscan.ui

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object Notifier {
    private const val CHANNEL = "warnings"

    fun warn(c: Context, f: Flagged) {
        val manager = c.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Smishing warnings", NotificationManager.IMPORTANCE_HIGH)
        )
        val open = PendingIntent.getActivity(
            c, f.id.toInt(),
            Intent(c, WarningActivity::class.java).putExtra("id", f.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val rules = f.matches.joinToString("\n") { Scanner.describe(it) }
        manager.notify(
            f.id.toInt(),
            Notification.Builder(c, CHANNEL)
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setContentTitle("Possible smishing from ${f.sender}")
                .setContentText(rules)
                .setStyle(Notification.BigTextStyle().bigText(rules))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        )
    }
}
