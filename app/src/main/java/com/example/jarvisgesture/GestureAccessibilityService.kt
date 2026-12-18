package com.example.jarvisgesture

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class GestureAccessibilityService : AccessibilityService() {

    companion object {
        var instance: GestureAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun performSwipe(isScrollUp: Boolean) {
        val dm = resources.displayMetrics
        val x = dm.widthPixels / 2f
        val startY = if (isScrollUp) dm.heightPixels * 0.78f else dm.heightPixels * 0.25f
        val endY = if (isScrollUp) dm.heightPixels * 0.22f else dm.heightPixels * 0.78f

        val path = Path().apply {
            moveTo(x, startY)
            lineTo(x, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 260)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    fun performCenterTap() {
        val dm = resources.displayMetrics
        val path = Path().apply { moveTo(dm.widthPixels / 2f, dm.heightPixels / 2f) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 60)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    fun clickButtonByDescription(keywords: List<String>): Boolean {
        val root = rootInActiveWindow ?: return false
        return findAndClick(root, keywords)
    }

    private fun findAndClick(node: AccessibilityNodeInfo?, keywords: List<String>): Boolean {
        if (node == null) return false
        val desc = node.contentDescription?.toString()?.lowercase() ?: ""
        val text = node.text?.toString()?.lowercase() ?: ""

        if (node.isClickable && keywords.any { desc.contains(it) || text.contains(it) }) {
            return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
        for (i in 0 until node.childCount) {
            if (findAndClick(node.getChild(i), keywords)) return true
        }
        return false
    }

    fun pressBack() = performGlobalAction(GLOBAL_ACTION_BACK)
}
