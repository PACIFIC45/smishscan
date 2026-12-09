package smishscan.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.widget.Button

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
        val column = page(Button(this).apply {
            text = "Paste a message to test"
            setOnClickListener { startActivity(Intent(context, TestActivity::class.java)) }
        })
        if (missing().isNotEmpty()) {
            column.addView(label("SmishScan can't warn you until SMS and notification access are allowed."))
            column.addView(Button(this).apply {
                text = "Allow access"
                setOnClickListener { requestPermissions(missing().toTypedArray(), 1) }
            })
        }
        column.addView(label("Flagged messages", 20f))
        val items = Store.all(this)
        if (items.isEmpty()) column.addView(label("None yet. Flagged texts will appear here."))
        items.forEach { f ->
            val time = DateFormat.format("MMM d, h:mm a", f.time)
            val rules = f.matches.joinToString { it.ruleId }
            column.addView(Button(this).apply {
                transformationMethod = null
                text = "${f.sender}, $time ($rules)\n${f.body.take(60)}"
                setOnClickListener {
                    startActivity(Intent(context, WarningActivity::class.java).putExtra("id", f.id))
                }
            })
        }
    }
}
