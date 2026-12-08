package smishscan.ui

import android.app.Activity
import android.os.Bundle

/** One flagged message: what it said, which rules matched, and where. */
class WarningActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val f = Store.all(this).find { it.id == intent.getLongExtra("id", -1) }
        if (f == null) {
            page(label("This message is no longer saved."))
            return
        }
        val column = page(
            label("Possible smishing", 24f),
            label("Don't open links or reply with personal details."),
            label("From ${f.sender}", 18f),
            label(f.body),
            label("Matched rules", 18f)
        )
        f.matches.forEach { column.addView(label(Scanner.describe(it))) }
        if (f.demo) column.addView(label("Demo result: the classifier isn't implemented yet."))
    }
}
