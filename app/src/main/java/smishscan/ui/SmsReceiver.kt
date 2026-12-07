package smishscan.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import smishscan.core.DfaBuilder
import smishscan.core.Rules
import smishscan.pipeline.SmishClassifier

/** PERSON C. Android calls this when an SMS arrives. */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val sender = messages.firstOrNull()?.originatingAddress ?: "unknown"
        // Multipart SMS arrive as several parts; join them back into one message.
        val body = messages.joinToString("") { it.messageBody ?: "" }

        val classifier = SmishClassifier(DfaBuilder.build(Rules.ALL))
        val verdict = classifier.classify(body)

        if (verdict.smishing) {
            // TODO (Person C): post a notification naming verdict.matches,
            // save {sender, body, matches, time} locally, open WarningActivity on tap.
        }
    }
}
