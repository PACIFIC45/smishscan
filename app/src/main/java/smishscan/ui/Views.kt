package smishscan.ui

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Build
import android.text.format.DateUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import smishscan.R
import smishscan.pipeline.Match
import smishscan.pipeline.Source
import kotlin.math.max

/*
 * Shared building blocks for the three screens. Screens are built in code, but every color, size,
 * text style and string comes from res/values (and res/values-night for dark mode).
 */

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

// ---------- Resources ----------

fun Context.px(dimen: Int): Int = resources.getDimensionPixelSize(dimen)

fun Context.colorOf(color: Int): Int = getColor(color)

/** Date and time in the phone's own locale and 12/24-hour setting, e.g. "Dec 9, 12:45 PM". */
fun Context.formatTime(time: Long): String = DateUtils.formatDateTime(
    this, time,
    DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH
)

fun Context.rounded(
    fill: Int,
    radius: Int,
    stroke: Int? = null,
    strokeWidth: Int = R.dimen.stroke_hairline
): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.RECTANGLE
    cornerRadius = resources.getDimension(radius)
    setColor(colorOf(fill))
    if (stroke != null) setStroke(px(strokeWidth), colorOf(stroke))
}

/** Touch feedback clipped to the same rounded shape as [content]. */
fun Context.ripple(content: Drawable, radius: Int, rippleColor: Int = R.color.ripple): RippleDrawable =
    RippleDrawable(ColorStateList.valueOf(colorOf(rippleColor)), content, rounded(R.color.ripple_mask, radius))

/** Outlined text box; the outline thickens and takes the primary color while focused. */
fun Context.inputBackground(): StateListDrawable = StateListDrawable().apply {
    addState(
        intArrayOf(android.R.attr.state_focused),
        rounded(R.color.surface, R.dimen.radius_input, R.color.primary, R.dimen.stroke_focus)
    )
    addState(intArrayOf(), rounded(R.color.surface, R.dimen.radius_input, R.color.outline_strong))
}

// ---------- Layout ----------

fun Context.column(): LinearLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

fun Context.row(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

/** Adds [view] full width below the previous child, [topSpace] (a dimen resource, 0 = none) apart. */
fun LinearLayout.add(view: View, topSpace: Int = 0, height: Int = WRAP): View {
    val params = LinearLayout.LayoutParams(MATCH, height)
    if (topSpace != 0) params.topMargin = resources.getDimensionPixelSize(topSpace)
    addView(view, params)
    return view
}

/** Adds [view] to a row so it takes the remaining width and wraps its text. */
fun LinearLayout.weighted(view: View): View {
    addView(view, LinearLayout.LayoutParams(0, WRAP, 1f))
    return view
}

/**
 * A scrolling page: [header] on top, then a padded content column (returned) for the screen to fill.
 * With [pinHeader] the header stays put while the content scrolls; otherwise it scrolls too.
 */
fun Activity.page(header: View, pinHeader: Boolean): LinearLayout {
    val content = column().apply {
        val p = px(R.dimen.screen_padding)
        setPadding(p, p, p, px(R.dimen.screen_padding_bottom))
    }
    val scroll = ScrollView(this).apply {
        id = R.id.page_scroll
        isFillViewport = true
    }
    val root = column()
    if (pinHeader) {
        root.addView(header, LinearLayout.LayoutParams(MATCH, WRAP))
        scroll.addView(content)
    } else {
        scroll.addView(column().apply {
            add(header)
            add(content)
        })
    }
    root.addView(scroll, LinearLayout.LayoutParams(MATCH, 0, 1f))
    setContentView(root)
    return content
}

/** Main-screen header: app mark, name and tagline on navy (same color as the status bar). */
fun Activity.brandHeader(): LinearLayout = row().apply {
    setBackgroundColor(colorOf(R.color.header))
    val h = px(R.dimen.screen_padding)
    val v = px(R.dimen.space_l)
    setPadding(h, v, h, v)
    addView(icon(R.drawable.ic_brand_mark, R.dimen.brand_mark, null, getString(R.string.cd_app_logo), R.dimen.space_m))
    val texts = column()
    texts.add(textView(getString(R.string.app_name), R.style.TextAppearance_SmishScan_HeaderTitle))
    texts.add(textView(getString(R.string.app_tagline), R.style.TextAppearance_SmishScan_HeaderSubtitle))
    weighted(texts)
}

/** Sub-screen header: back button and title on navy. */
fun Activity.topBar(title: String): LinearLayout = row().apply {
    setBackgroundColor(colorOf(R.color.header))
    minimumHeight = px(R.dimen.top_bar_height)
    setPadding(px(R.dimen.space_xs), 0, px(R.dimen.screen_padding), 0)
    val back = ImageButton(context).apply {
        setImageResource(R.drawable.ic_arrow_back)
        imageTintList = ColorStateList.valueOf(colorOf(R.color.on_header))
        background = RippleDrawable(ColorStateList.valueOf(colorOf(R.color.ripple_on_header)), null, null)
        val p = px(R.dimen.space_m)
        setPadding(p, p, p, p)
        contentDescription = getString(R.string.cd_back)
        setOnClickListener { finish() }
    }
    addView(back, LinearLayout.LayoutParams(px(R.dimen.touch_target), px(R.dimen.touch_target)).apply {
        marginEnd = px(R.dimen.space_xs)
    })
    weighted(textView(title, R.style.TextAppearance_SmishScan_TopBarTitle))
}

// ---------- Components ----------

fun Context.textView(
    value: CharSequence,
    appearance: Int = R.style.TextAppearance_SmishScan_Body,
    color: Int? = null
): TextView = TextView(this).apply {
    setTextAppearance(appearance)
    if (color != null) setTextColor(colorOf(color))
    text = value
}

fun Context.sectionTitle(value: String): TextView =
    textView(value, R.style.TextAppearance_SmishScan_Section).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isAccessibilityHeading = true
    }

/**
 * A square icon. [description] null marks it decorative (screen readers skip it).
 * [endGap] is a dimen resource for the space after it in a row (0 = none).
 */
fun Context.icon(image: Int, size: Int, tint: Int?, description: String?, endGap: Int = 0): ImageView =
    ImageView(this).apply {
        setImageResource(image)
        if (tint != null) imageTintList = ColorStateList.valueOf(colorOf(tint))
        contentDescription = description
        if (description == null) importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        layoutParams = LinearLayout.LayoutParams(px(size), px(size)).apply {
            if (endGap != 0) marginEnd = px(endGap)
        }
    }

/** Rounded card with padding. Give [onClick] to make the whole card tappable (with ripple). */
fun Context.card(
    fill: Int = R.color.surface,
    stroke: Int? = R.color.outline,
    onClick: (() -> Unit)? = null
): LinearLayout = column().apply {
    val p = px(R.dimen.card_padding)
    setPadding(p, p, p, p)
    val shape = rounded(fill, R.dimen.radius_card, stroke)
    if (onClick == null) {
        background = shape
    } else {
        background = ripple(shape, R.dimen.radius_card)
        minimumHeight = px(R.dimen.touch_target)
        isFocusable = true
        setOnClickListener { onClick() }
    }
}

fun Context.primaryButton(label: String, onClick: () -> Unit): Button = Button(this).apply {
    text = label
    setTextAppearance(R.style.TextAppearance_SmishScan_Button)
    setTextColor(colorOf(R.color.on_primary))
    isAllCaps = false
    background = ripple(rounded(R.color.primary, R.dimen.radius_button), R.dimen.radius_button, R.color.ripple_on_primary)
    stateListAnimator = null
    minHeight = px(R.dimen.touch_target)
    minimumHeight = px(R.dimen.touch_target)
    val h = px(R.dimen.button_padding_h)
    val v = px(R.dimen.button_padding_v)
    setPadding(h, v, h, v)
    setOnClickListener { onClick() }
}

/** Small non-interactive label (rule chips, source badges). */
fun Context.chip(label: String, fill: Int, ink: Int, stroke: Int? = null): TextView =
    textView(label, R.style.TextAppearance_SmishScan_Chip, ink).apply {
        val h = px(R.dimen.chip_padding_h)
        val v = px(R.dimen.chip_padding_v)
        setPadding(h, v, h, v)
        background = rounded(fill, R.dimen.radius_chip, stroke)
        gravity = Gravity.CENTER
    }

/** Tappable outlined pill with a full 48dp touch target. */
fun Context.actionChip(label: String, onClick: () -> Unit): TextView =
    textView(label, R.style.TextAppearance_SmishScan_ActionChip).apply {
        val h = px(R.dimen.action_chip_padding_h)
        setPadding(h, 0, h, 0)
        minHeight = px(R.dimen.touch_target)
        gravity = Gravity.CENTER
        background = ripple(rounded(R.color.surface, R.dimen.radius_pill, R.color.outline_strong), R.dimen.radius_pill)
        isFocusable = true
        setOnClickListener { onClick() }
    }

fun Context.divider(): View = View(this).apply { setBackgroundColor(colorOf(R.color.outline)) }

/** A line of body text with a small dot in front. */
fun Context.bulletRow(value: String): LinearLayout = row().apply {
    gravity = Gravity.TOP
    val dot = View(context).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(colorOf(R.color.primary))
        }
    }
    addView(dot, LinearLayout.LayoutParams(px(R.dimen.bullet), px(R.dimen.bullet)).apply {
        topMargin = px(R.dimen.bullet_offset)
        marginEnd = px(R.dimen.space_m)
    })
    weighted(textView(value))
}

/** Caption with an info icon, e.g. the demo-result note. */
fun Context.note(value: String, ink: Int = R.color.text_secondary): LinearLayout = row().apply {
    addView(icon(R.drawable.ic_info, R.dimen.icon_s, ink, getString(R.string.cd_info), R.dimen.space_s))
    weighted(textView(value, R.style.TextAppearance_SmishScan_Caption, ink))
}

// ---------- Rule chips ----------

fun Context.sourceName(source: Source): String = getString(
    when (source) {
        Source.TEXT -> R.string.source_text
        Source.LINK -> R.string.source_link
    }
)

/** Background and text color for each rule's chip. */
private fun ruleColors(ruleId: String): Pair<Int, Int> = when (ruleId) {
    "R1" -> R.color.rule_r1_bg to R.color.rule_r1_fg
    "R2" -> R.color.rule_r2_bg to R.color.rule_r2_fg
    "R3" -> R.color.rule_r3_bg to R.color.rule_r3_fg
    "R4" -> R.color.rule_r4_bg to R.color.rule_r4_fg
    "R5" -> R.color.rule_r5_bg to R.color.rule_r5_fg
    "R6" -> R.color.rule_r6_bg to R.color.rule_r6_fg
    else -> R.color.rule_other_bg to R.color.rule_other_fg
}

/** Colored chip naming the rule ("R6"), or the rule and where it was found ("R6 · link"). */
fun Context.ruleChip(match: Match, showSource: Boolean): TextView {
    val (fill, ink) = ruleColors(match.ruleId)
    val source = sourceName(match.source)
    val label = if (showSource) getString(R.string.chip_rule_source, match.ruleId, source) else match.ruleId
    return chip(label, fill, ink).apply {
        contentDescription = getString(R.string.cd_rule_chip, match.ruleId, source)
    }
}

fun Context.sourceBadge(source: Source): TextView = chip(
    getString(R.string.badge_found_in, sourceName(source)),
    R.color.surface, R.color.text_secondary, R.color.outline_strong
)

/** One matched rule: chip, text/link badge, and the plain-language description from Scanner. */
fun Context.ruleRow(match: Match): LinearLayout = card().apply {
    val tags = FlowLayout(context)
    tags.addView(ruleChip(match, showSource = false))
    tags.addView(sourceBadge(match.source))
    add(tags)
    add(textView(Scanner.describe(match)), R.dimen.space_s)
}

/** Lays children out left to right and starts a new line when the row is full (for chips). */
class FlowLayout(context: Context) : ViewGroup(context) {
    private val hGap = context.resources.getDimensionPixelSize(R.dimen.space_s)
    private val vGap = context.resources.getDimensionPixelSize(R.dimen.space_s)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val bounded = MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED
        val available = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        val childWidthSpec =
            if (bounded) MeasureSpec.makeMeasureSpec(max(available, 0), MeasureSpec.AT_MOST)
            else MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        val childHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)

        var x = 0
        var y = 0
        var lineHeight = 0
        var widest = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue
            child.measure(childWidthSpec, childHeightSpec)
            if (bounded && x > 0 && x + child.measuredWidth > available) {
                x = 0
                y += lineHeight + vGap
                lineHeight = 0
            }
            x += child.measuredWidth
            widest = max(widest, x)
            x += hGap
            lineHeight = max(lineHeight, child.measuredHeight)
        }
        setMeasuredDimension(
            View.resolveSize(widest + paddingLeft + paddingRight, widthMeasureSpec),
            View.resolveSize(y + lineHeight + paddingTop + paddingBottom, heightMeasureSpec)
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val available = r - l - paddingLeft - paddingRight
        var x = 0
        var y = 0
        var lineHeight = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue
            val w = child.measuredWidth
            val h = child.measuredHeight
            if (x > 0 && x + w > available) {
                x = 0
                y += lineHeight + vGap
                lineHeight = 0
            }
            child.layout(paddingLeft + x, paddingTop + y, paddingLeft + x + w, paddingTop + y + h)
            x += w + hGap
            lineHeight = max(lineHeight, h)
        }
    }
}
