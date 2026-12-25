package com.jarvis.firststeps

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class FocusBlockerService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event?.eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui") return
        val prefs = getSharedPreferences("jarvis_focus", Context.MODE_PRIVATE)
        val active = prefs.getBoolean("active", false)
        val pauseUntil = prefs.getLong("break_until", 0L)
        if (!active || System.currentTimeMillis() < pauseUntil) return
        val profile = prefs.getString("profile", "Study") ?: "Study"
        val blocked = prefs.getStringSet("blocked_$profile", emptySet()) ?: emptySet()
        if (pkg !in blocked) return
        // Do not interfere with emergency calling or core system settings.
        if (pkg in setOf("com.android.phone", "com.google.android.dialer", "com.android.dialer")) return
        performGlobalAction(GLOBAL_ACTION_HOME)
        Toast.makeText(this, "${profile} Focus Mode is active", Toast.LENGTH_SHORT).show()
    }

    override fun onInterrupt() = Unit

    companion object {
        fun refresh(context: Context) {
            // The service reads the latest preferences on every app-switch event.
        }
    }
}
