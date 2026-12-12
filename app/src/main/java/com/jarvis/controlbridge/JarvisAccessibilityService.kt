package com.jarvis.controlbridge

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** User-enabled screen-control service. No events or screen content are uploaded. */
class JarvisAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No screen text, notifications, or events are stored.
    }

    override fun onInterrupt() {}

    fun performBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)
    fun performHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    fun tap(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float): Boolean {
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 350))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun clickVisibleText(label: String): Boolean {
        if (label.isBlank() || label.length > 120) return false
        val root = rootInActiveWindow ?: return false
        return try {
            root.findAccessibilityNodeInfosByText(label).orEmpty()
                .firstOrNull { it.isVisibleToUser && it.isClickable }
                ?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
        } finally {
            root.recycle()
        }
    }

    /** Reads visible accessibility text only when the user explicitly requests a screen summary. */
    fun captureVisibleText(maxChars: Int = 2500): String {
        val root = rootInActiveWindow ?: return "No active screen is available."
        return try {
            val output = linkedSetOf<String>()
            var visited = 0
            fun walk(node: AccessibilityNodeInfo?) {
                if (node == null || visited >= 100 || output.sumOf { it.length } >= maxChars) return
                visited++
                if (node.isVisibleToUser) {
                    val value = (node.text?.toString() ?: node.contentDescription?.toString())
                        ?.trim()?.replace(Regex("\\\\s+"), " ")
                    if (!value.isNullOrBlank() && value.length <= 300) output.add(value)
                }
                for (i in 0 until node.childCount) walk(node.getChild(i))
            }
            walk(root)
            output.joinToString("\\n").take(maxChars).ifBlank { "No readable text found on this screen." }
        } finally {
            root.recycle()
        }
    }

    fun typeIntoFocusedField(value: String): Boolean {
        if (value.length > 2000) return false
        val root = rootInActiveWindow ?: return false
        return try {
            val node = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
            val args = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
            }
            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        } finally {
            root.recycle()
        }
    }

    companion object {
        @Volatile var instance: JarvisAccessibilityService? = null
            private set
    }
}
