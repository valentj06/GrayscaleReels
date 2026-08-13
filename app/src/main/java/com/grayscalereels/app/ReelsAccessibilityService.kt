package com.grayscalereels.app

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo

private const val INSTAGRAM_PACKAGE = "com.instagram.android"

// how long a foreground change has to hold before it actually toggles, avoids flicker on quick app switches
private const val DEBOUNCE_MS = 400L
// min gap between real toggles, some launchers fire multiple events during one animation
private const val MIN_MS_BETWEEN_WRITES = 300L

class ReelsAccessibilityService : AccessibilityService() {

    @Volatile private var grayscaleCurrentlyOn = false
    @Volatile private var pendingTarget: Boolean? = null
    @Volatile private var lastAppliedAtMs: Long = 0L

    private val debounceToken = Any()
    private lateinit var bgThread: HandlerThread
    private lateinit var bgHandler: Handler

    override fun onServiceConnected() {
        super.onServiceConnected()
        bgThread = HandlerThread("GrayscaleReelsWorker").also { it.start() }
        bgHandler = Handler(bgThread.looper)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (!::bgHandler.isInitialized) return

        // skip stuff like the volume dialog or notifications, only care about real app windows
        val windowType = windows.firstOrNull { it.id == event.windowId }?.type
        if (windowType != null && windowType != AccessibilityWindowInfo.TYPE_APPLICATION) return

        val foregroundPackage = event.packageName?.toString() ?: return
        val shouldBeGrayscale = foregroundPackage == INSTAGRAM_PACKAGE

        bgHandler.removeCallbacksAndMessages(debounceToken)

        if (shouldBeGrayscale == grayscaleCurrentlyOn) {
            pendingTarget = null
            return
        }

        pendingTarget = shouldBeGrayscale
        scheduleToggle(shouldBeGrayscale, DEBOUNCE_MS)
    }

    private fun scheduleToggle(target: Boolean, delayMs: Long) {
        bgHandler.postAtTime(
            {
                if (pendingTarget != target) return@postAtTime

                val sinceLastWrite = SystemClock.uptimeMillis() - lastAppliedAtMs
                if (sinceLastWrite < MIN_MS_BETWEEN_WRITES) {
                    scheduleToggle(target, MIN_MS_BETWEEN_WRITES - sinceLastWrite)
                } else {
                    applyGrayscale(target)
                }
            },
            debounceToken,
            SystemClock.uptimeMillis() + delayMs
        )
    }

    private fun applyGrayscale(enabled: Boolean) {
        // turning grayscale off is always allowed, only "on" checks the switch
        if (enabled && !Prefs.isMasterEnabled(this)) return
        if (GrayscaleWriter.write(this, enabled)) {
            grayscaleCurrentlyOn = enabled
            lastAppliedAtMs = SystemClock.uptimeMillis()
        }
    }

    override fun onInterrupt() {
        if (::bgHandler.isInitialized) {
            bgHandler.removeCallbacksAndMessages(debounceToken)
            bgHandler.post { applyGrayscale(false) }
        } else {
            applyGrayscale(false)
        }
    }

    override fun onDestroy() {
        if (::bgHandler.isInitialized) {
            bgHandler.removeCallbacksAndMessages(debounceToken)
            bgHandler.post { applyGrayscale(false) }
            bgThread.quitSafely()
        }
        super.onDestroy()
    }
}
