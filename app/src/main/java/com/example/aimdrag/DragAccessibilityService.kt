package com.example.aimdrag
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class DragAccessibilityService : AccessibilityService() {
    companion object { var instance: DragAccessibilityService? = null; private set }
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    fun tapAndDrag(x: Float, y: Float, dragPx: Float, dragMs: Long) {
        val path = Path().apply { moveTo(x, y); lineTo(x, y + dragPx) }
        val stroke = GestureDescription.StrokeDescription(path, 0, dragMs)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
