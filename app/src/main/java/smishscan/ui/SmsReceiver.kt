package smishscan.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

/** PERSON C. Android calls this when an SMS arrives. */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val sender = messages.firstOrNull()?.originatingAddress ?: "unknown"
        // Multipart SMS arrive as several parts; join them back into one message.
        val body = messages.joinToString("") { it.messageBody ?: "" }

        val result = Scanner.scan(body)
        if (!result.verdict.smishing) return

        val now = System.currentTimeMillis()
        val flagged = Flagged(now, sender, body, result.verdict.matches, now, result.demo)
        Store.add(context, flagged)
        Notifier.warn(context, flagged)
    }
}
