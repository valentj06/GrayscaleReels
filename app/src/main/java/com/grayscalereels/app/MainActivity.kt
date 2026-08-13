package com.grayscalereels.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

private const val GREEN = 0xFF2E7D32.toInt()
private const val RED = 0xFFC62828.toInt()

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.open_accessibility_settings_button).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
        setUpMasterSwitch()
    }

    private fun refreshStatus() {
        val serviceEnabled = isAccessibilityServiceEnabled()
        val permissionGranted = GrayscaleWriter.hasPermission(this)

        findViewById<TextView>(R.id.status_service).apply {
            text = if (serviceEnabled) "Accessibility service: on" else "Accessibility service: off"
            setTextColor(if (serviceEnabled) GREEN else RED)
        }

        findViewById<TextView>(R.id.status_permission).apply {
            text = if (permissionGranted) "Permission: granted" else "Permission: not granted"
            setTextColor(if (permissionGranted) GREEN else RED)
        }

        findViewById<LinearLayout>(R.id.setup_section).visibility =
            if (serviceEnabled && permissionGranted) View.GONE else View.VISIBLE
    }

    private fun setUpMasterSwitch() {
        val switch = findViewById<Switch>(R.id.master_switch)

        switch.setOnCheckedChangeListener(null)
        switch.isChecked = Prefs.isMasterEnabled(this)

        switch.setOnCheckedChangeListener { _, isChecked ->
            Prefs.setMasterEnabled(this, isChecked)
            if (!isChecked) {
                GrayscaleWriter.write(this, false)
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = "$packageName/${ReelsAccessibilityService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return TextUtils.SimpleStringSplitter(':').apply { setString(enabledServices) }
            .asSequence().contains(expected)
    }
}

private fun TextUtils.SimpleStringSplitter.asSequence(): Sequence<String> = sequence {
    while (hasNext()) yield(next())
}
