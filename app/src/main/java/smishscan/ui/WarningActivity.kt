package smishscan.ui

import android.app.Activity
import android.os.Bundle
import android.view.View
import smishscan.R

/** One flagged message: what it said, which rules matched, and where. */
class WarningActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = page(topBar(getString(R.string.title_warning)), pinHeader = true)

        val f = Store.all(this).find { it.id == intent.getLongExtra("id", -1) }
        if (f == null) {
            content.add(card().apply { add(textView(getString(R.string.not_saved))) })
            return
        }

        content.add(banner())

        content.add(sectionTitle(getString(R.string.message_section)), R.dimen.space_xl)
        content.add(messageCard(f), R.dimen.space_s)

        content.add(sectionTitle(getString(R.string.why_flagged)), R.dimen.space_xl)
        f.matches.forEach { content.add(ruleRow(it), R.dimen.space_s) }
        if (f.demo) content.add(note(getString(R.string.demo_note)), R.dimen.space_m)

        content.add(sectionTitle(getString(R.string.what_to_do)), R.dimen.space_xl)
        content.add(tipsCard(), R.dimen.space_s)
    }

    private fun banner(): View = card(R.color.danger, stroke = null).apply {
        val line = row()
        line.addView(icon(R.drawable.ic_warning, R.dimen.icon_l, R.color.on_danger, getString(R.string.cd_warning), R.dimen.space_m))
        val texts = column()
        texts.add(textView(getString(R.string.warning_title), R.style.TextAppearance_SmishScan_Title, R.color.on_danger))
        texts.add(
            textView(getString(R.string.warning_subtitle), R.style.TextAppearance_SmishScan_Body, R.color.on_danger),
            R.dimen.space_xs
        )
        line.weighted(texts)
        add(line)
    }

    private fun messageCard(f: Flagged): View = card().apply {
        add(textView(getString(R.string.from_label), R.style.TextAppearance_SmishScan_Caption))
        add(textView(f.sender, R.style.TextAppearance_SmishScan_CardTitle).apply {
            setTextIsSelectable(true)
        }, R.dimen.space_xxs)
        add(
            textView(getString(R.string.received_label, formatTime(f.time)), R.style.TextAppearance_SmishScan_Caption),
            R.dimen.space_xxs
        )
        add(divider(), R.dimen.space_m, px(R.dimen.stroke_hairline))
        add(textView(f.body).apply { setTextIsSelectable(true) }, R.dimen.space_m)
    }

    private fun tipsCard(): View = card().apply {
        add(bulletRow(getString(R.string.tip_links)))
        add(bulletRow(getString(R.string.tip_reply)), R.dimen.space_s)
        add(bulletRow(getString(R.string.tip_contact)), R.dimen.space_s)
    }
}
