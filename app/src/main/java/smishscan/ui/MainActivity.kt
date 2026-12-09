package smishscan.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import smishscan.R

/** Flagged-message list, permission request, and the way into the test screen. */
class MainActivity : Activity() {

    private val needed = buildList {
        add(Manifest.permission.RECEIVE_SMS)
        if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun missing() =
        needed.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null && missing().isNotEmpty()) {
            requestPermissions(missing().toTypedArray(), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    override fun onRequestPermissionsResult(code: Int, permissions: Array<out String>, results: IntArray) {
        render()
    }

    private fun render() {
        val content = page(brandHeader(), pinHeader = false)
        content.add(statusCard())
        content.add(primaryButton(getString(R.string.action_test_message)) {
            startActivity(Intent(this, TestActivity::class.java))
        }, R.dimen.space_l)
        content.add(sectionTitle(getString(R.string.flagged_title)), R.dimen.space_xl)
        val items = Store.all(this)
        if (items.isEmpty()) content.add(emptyState(), R.dimen.space_s)
        items.forEach { content.add(flaggedCard(it), R.dimen.space_s) }
    }

    /** Green "on" when every needed permission is granted, amber "off" with a fix-it button otherwise. */
    private fun statusCard(): View {
        val off = missing().isNotEmpty()
        val ink = if (off) R.color.on_warning_container else R.color.on_safe_container
        val box = card(if (off) R.color.warning_container else R.color.safe_container, stroke = null)

        val line = row()
        line.addView(
            icon(
                if (off) R.drawable.ic_shield_alert else R.drawable.ic_shield_check,
                R.dimen.icon_l, ink,
                getString(if (off) R.string.cd_status_off else R.string.cd_status_on),
                R.dimen.space_m
            )
        )
        val texts = column()
        texts.add(
            textView(
                getString(if (off) R.string.status_off_title else R.string.status_on_title),
                R.style.TextAppearance_SmishScan_Section, ink
            )
        )
        texts.add(
            textView(
                getString(if (off) R.string.status_off_body else R.string.status_on_body),
                R.style.TextAppearance_SmishScan_Body, ink
            ),
            R.dimen.space_xs
        )
        line.weighted(texts)
        box.add(line)

        if (off) {
            box.add(primaryButton(getString(R.string.allow_access)) {
                requestPermissions(missing().toTypedArray(), 1)
            }, R.dimen.space_m)
        }
        return box
    }

    private fun flaggedCard(f: Flagged): View {
        val time = formatTime(f.time)
        val box = card(onClick = {
            startActivity(Intent(this, WarningActivity::class.java).putExtra("id", f.id))
        })
        box.contentDescription =
            getString(R.string.cd_flagged_card, f.sender, time, f.matches.joinToString { it.ruleId })

        box.add(textView(f.sender, R.style.TextAppearance_SmishScan_CardTitle).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        box.add(textView(time, R.style.TextAppearance_SmishScan_Caption), R.dimen.space_xxs)
        box.add(textView(f.body, R.style.TextAppearance_SmishScan_BodySecondary).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }, R.dimen.space_s)
        val chips = FlowLayout(this)
        f.matches.forEach { chips.addView(ruleChip(it, showSource = true)) }
        box.add(chips, R.dimen.space_m)

        // The card's own description already covers its contents; don't read them twice.
        for (i in 0 until box.childCount) {
            box.getChildAt(i).importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        return box
    }

    private fun emptyState(): View = card().apply {
        gravity = Gravity.CENTER_HORIZONTAL
        addView(icon(R.drawable.ic_shield_check, R.dimen.icon_xl, R.color.text_secondary, null))
        add(textView(getString(R.string.empty_title), R.style.TextAppearance_SmishScan_Section).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }, R.dimen.space_s)
        add(textView(getString(R.string.empty_body), R.style.TextAppearance_SmishScan_BodySecondary).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }, R.dimen.space_xs)
    }
}
