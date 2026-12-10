package com.example.autotext2

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class TextClickService : AccessibilityService() {

    companion object {
        val STEPS = listOf("Commencer", "Suivre", "Vérifier", "Suivant")
        const val INTERVAL_MS = 1500L
        const val COOLDOWN_MS = 1500L

        @Volatile
        var lastStatus: String = "Tsy mbola velona ny service"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var lastTapAt = 0L

    private val scanner = object : Runnable {
        override fun run() {
            try {
                scanAndTap()
            } catch (t: Throwable) {
                lastStatus = "Error: ${t.javaClass.simpleName}"
            }
            handler.postDelayed(this, INTERVAL_MS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        lastStatus = "Service velona"
        handler.removeCallbacks(scanner)
        handler.post(scanner)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        lastStatus = "Service tapaka"
        handler.removeCallbacks(scanner)
    }

    override fun onDestroy() {
        handler.removeCallbacks(scanner)
        super.onDestroy()
    }

    private fun scanAndTap() {
        val now = SystemClock.uptimeMillis()
        if (now - lastTapAt < COOLDOWN_MS) return

        val root = rootInActiveWindow
        if (root == null) {
            lastStatus = "Velona fa 0 singa"
            return
        }

        for (label in STEPS) {
            val match = findNodeByText(root, label) ?: continue
            val rect = Rect()
            match.getBoundsInScreen(rect)
            if (!rect.isEmpty) {
                lastTapAt = now
                lastStatus = "Notsindriana: $label"
                tap(rect.exactCenterX(), rect.exactCenterY())
                return
            }
        }
        lastStatus = "Mahita efijery, tsy mbola misy soratra"
    }

    private fun findNodeByText(node: AccessibilityNodeInfo, target: String): AccessibilityNodeInfo? {
        val text = node.text?.toString().orEmpty()
        val desc = node.contentDescription?.toString().orEmpty()
        if (text.contains(target, ignoreCase = true) || desc.contains(target, ignoreCase = true)) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findNodeByText(child, target)
            if (found != null) return found
        }
        return null
    }

    private fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 80L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }
}
