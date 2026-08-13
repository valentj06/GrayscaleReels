package com.grayscalereels.app

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log

private const val TAG = "GrayscaleReels"

object GrayscaleWriter {

    fun hasPermission(context: Context): Boolean =
        context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun write(context: Context, enabled: Boolean): Boolean {
        if (!hasPermission(context)) {
            Log.w(TAG, "WRITE_SECURE_SETTINGS not granted")
            return false
        }

        return try {
            Settings.Secure.putInt(
                context.contentResolver,
                "accessibility_display_daltonizer_enabled",
                if (enabled) 1 else 0
            )
            if (enabled) {
                Settings.Secure.putInt(context.contentResolver, "accessibility_display_daltonizer", 0) // 0 = grayscale
            }
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to write grayscale setting", e)
            false
        }
    }
}
