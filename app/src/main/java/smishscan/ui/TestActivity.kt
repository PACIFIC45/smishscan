package smishscan.ui

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText

/** Paste any message and scan it. Nothing is saved. */
class TestActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = EditText(this).apply {
            id = android.R.id.edit   // lets Android keep the text on rotation
            hint = "Paste a message here"
            minLines = 4
        }
        val output = label("")
        val scan = Button(this).apply {
            text = "Scan message"
            setOnClickListener {
                val result = Scanner.scan(input.text.toString())
                val summary =
                    if (!result.verdict.smishing) "No rule matched. That doesn't guarantee it's safe."
                    else "Possible smishing\n" +
                        result.verdict.matches.joinToString("\n") { Scanner.describe(it) }
                output.text =
                    if (result.demo) "$summary\n\nDemo result: the classifier isn't implemented yet."
                    else summary
            }
        }
        page(input, scan, output)
    }
}
