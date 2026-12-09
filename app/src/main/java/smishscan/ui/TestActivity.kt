package smishscan.ui

import android.app.Activity
import android.graphics.Rect
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import smishscan.R

/** Paste any message and scan it. Nothing is saved. */
class TestActivity : Activity() {

    private lateinit var input: EditText
    private lateinit var result: LinearLayout

    /** The message the result card is showing, so the result can be redrawn after rotation. */
    private var scanned: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = page(topBar(getString(R.string.title_test)), pinHeader = true)

        content.add(textView(getString(R.string.test_intro), R.style.TextAppearance_SmishScan_BodySecondary))

        input = EditText(this).apply {
            id = android.R.id.edit   // lets Android keep the text on rotation
            setTextAppearance(R.style.TextAppearance_SmishScan_Body)
            hint = getString(R.string.test_hint)
            setHintTextColor(colorOf(R.color.text_hint))
            minLines = 4
            gravity = Gravity.TOP or Gravity.START
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            background = inputBackground()
            val p = px(R.dimen.input_padding)
            setPadding(p, p, p, p)
        }
        content.add(input, R.dimen.space_m)

        content.add(textView(getString(R.string.try_example), R.style.TextAppearance_SmishScan_Caption), R.dimen.space_l)
        val examples = FlowLayout(this)
        examples.addView(actionChip(getString(R.string.example_smishing_label)) { useExample(R.string.example_smishing_text) })
        examples.addView(actionChip(getString(R.string.example_normal_label)) { useExample(R.string.example_normal_text) })
        content.add(examples, R.dimen.space_s)

        content.add(primaryButton(getString(R.string.scan_message)) {
            showResult(input.text.toString())
            hideKeyboard()
        }, R.dimen.space_l)

        result = column()
        content.add(result, R.dimen.space_l)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SCANNED, scanned)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        savedInstanceState.getString(KEY_SCANNED)?.let { showResult(it) }
    }

    private fun useExample(text: Int) {
        input.setText(getString(text))
        input.setSelection(input.text.length)
        scanned = null
        result.removeAllViews()
    }

    private fun showResult(message: String) {
        scanned = message
        val scan = Scanner.scan(message)
        val smishing = scan.verdict.smishing
        val ink = if (smishing) R.color.on_danger_container else R.color.on_safe_container
        val box = card(if (smishing) R.color.danger_container else R.color.safe_container, stroke = null)

        val title = getString(if (smishing) R.string.result_smish_title else R.string.result_safe_title)
        val heading = row()
        heading.addView(
            icon(
                if (smishing) R.drawable.ic_warning else R.drawable.ic_check_circle,
                R.dimen.icon_l, ink,
                getString(if (smishing) R.string.cd_warning else R.string.cd_no_match),
                R.dimen.space_m
            )
        )
        heading.weighted(textView(title, R.style.TextAppearance_SmishScan_Section, ink))
        box.add(heading)

        if (smishing) {
            scan.verdict.matches.forEach { box.add(ruleRow(it), R.dimen.space_s) }
        } else {
            box.add(
                textView(getString(R.string.result_safe_body), R.style.TextAppearance_SmishScan_Body, ink),
                R.dimen.space_s
            )
        }
        if (scan.demo) box.add(note(getString(R.string.demo_note), ink), R.dimen.space_m)

        result.removeAllViews()
        result.add(box)
        result.announceForAccessibility(title)
        // Bring the result into view (it can be below the fold on small screens or with large fonts).
        result.post { result.requestRectangleOnScreen(Rect(0, 0, result.width, result.height)) }
    }

    private fun hideKeyboard() {
        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(input.windowToken, 0)
    }

    private companion object {
        const val KEY_SCANNED = "scanned"
    }
}
