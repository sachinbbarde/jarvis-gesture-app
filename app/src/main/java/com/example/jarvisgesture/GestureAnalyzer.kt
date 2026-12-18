package com.example.jarvisgesture

import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult

class GestureAnalyzer {
    private var lastActionTime = 0L
    private var lastIndexY: Float? = null
    private val cooldownMs = 900L

    fun processResult(result: GestureRecognizerResult) {
        val now = System.currentTimeMillis()
        if (now - lastActionTime < cooldownMs) return

        val service = GestureAccessibilityService.instance ?: return

        // 1. Check predefined MediaPipe gestures (Thumb_Up, Thumb_Down, etc.)
        val gestureName = result.gestures().firstOrNull()?.firstOrNull()?.categoryName()
        when (gestureName) {
            "Thumb_Up" -> {
                if (!service.clickButtonByDescription(listOf("like"))) {
                    service.performCenterTap() // fallback
                }
                lastActionTime = now
                return
            }
            "Thumb_Down" -> {
                service.clickButtonByDescription(listOf("dislike"))
                lastActionTime = now
                return
            }
            "Open_Palm" -> {
                service.performCenterTap()
                lastActionTime = now
                return
            }
            "Closed_Fist" -> {
                service.pressBack()
                lastActionTime = now
                return
            }
        }

        // 2. Check vertical index finger motion (Landmark #8 = index fingertip)
        val landmarks = result.landmarks().firstOrNull() ?: return
        val currentY = landmarks[8].y()
        val prevY = lastIndexY
        lastIndexY = currentY

        if (prevY != null) {
            val deltaY = currentY - prevY
            if (deltaY < -0.14f) {
                service.performSwipe(isScrollUp = true)
                lastActionTime = now
                lastIndexY = null
            } else if (deltaY > 0.14f) {
                service.performSwipe(isScrollUp = false)
                lastActionTime = now
                lastIndexY = null
            }
        }
    }
}
