package smishscan.ui

import android.app.Activity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

fun Activity.dp(v: Int) = (v * resources.displayMetrics.density).toInt()

fun Activity.label(value: String, size: Float = 16f) = TextView(this).apply {
    text = value
    textSize = size
    setPadding(0, dp(8), 0, dp(8))
}

/** A scrolling vertical page holding the given views. */
fun Activity.page(vararg views: View): LinearLayout {
    val column = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(12), dp(20), dp(20))
        views.forEach { addView(it) }
    }
    setContentView(ScrollView(this).apply { addView(column) })
    return column
}
