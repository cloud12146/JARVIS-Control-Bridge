package com.jarvis.controlbridge

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * User-enabled accessibility entry point. It intentionally exposes no public,
 * unauthenticated command receiver. A later authenticated loopback bridge will
 * call only allowlisted operations after pairing.
 */
class JarvisAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events are not recorded or uploaded.
    }

    override fun onInterrupt() {
        // Nothing to interrupt.
    }

    fun performBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)

    fun performHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    fun tap(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun clickVisibleText(label: String): Boolean {
        if (label.isBlank() || label.length > 120) return false
        val root = rootInActiveWindow ?: return false
        return try {
            val nodes = root.findAccessibilityNodeInfosByText(label)
            nodes.orEmpty().firstOrNull { it.isVisibleToUser && it.isClickable }?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
        } finally {
            root.recycle()
        }
    }
}
