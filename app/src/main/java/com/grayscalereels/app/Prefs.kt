package com.grayscalereels.app

import android.content.Context

private const val PREFS_NAME = "grayscale_reels_prefs"
private const val KEY_MASTER_ENABLED = "master_enabled"

object Prefs {
    fun isMasterEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_MASTER_ENABLED, true)

    fun setMasterEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_MASTER_ENABLED, enabled)
            .apply()
    }
}
