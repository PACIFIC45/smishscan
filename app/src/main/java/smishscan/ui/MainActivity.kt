package smishscan.ui

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/** PERSON C. Placeholder. Replace with: permission request, flagged list, "paste a message to test" screen. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply { text = "SmishScan" ; textSize = 24f; setPadding(48, 96, 48, 48) })
    }
}
