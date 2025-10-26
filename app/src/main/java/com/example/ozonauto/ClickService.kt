package com.example.ozonauto

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class ClickService : AccessibilityService() {

    companion object {
        private const val TAG = "ClickService"
        private var instance: ClickService? = null

        fun clickAtPoint(x: Int, y: Int): Boolean {
            Log.d(TAG, "📞 Вызов clickAtPoint из Activity: ($x, $y)")
            val result = instance?.performClick(x, y) ?: false
            Log.d(TAG, "📞 Результат clickAtPoint: $result")
            return result
        }

        fun isServiceConnected(): Boolean {
            val connected = instance != null
            Log.d(TAG, "🔌 Проверка подключения сервиса: $connected")
            return connected
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d(TAG, "🎉 Сервис ПОДКЛЮЧЕН к системе")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Log.d(TAG, "💀 Сервис ОТКЛЮЧЕН")
    }

    override fun onInterrupt() {
        Log.d(TAG, "⚠️ Сервис прерван")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Логируем события доступности если нужно
    }

    private fun performClick(x: Int, y: Int): Boolean {
        Log.d(TAG, "🎯 ВЫПОЛНЕНИЕ КЛИКА в ($x, $y)")

        return try {
            val path = Path()
            path.moveTo(x.toFloat(), y.toFloat())

            val gestureBuilder = GestureDescription.Builder()
            val stroke = GestureDescription.StrokeDescription(path, 0, 50)
            gestureBuilder.addStroke(stroke)

            val gesture = gestureBuilder.build()
            Log.d(TAG, "🔄 Отправка жеста системе...")

            val result = dispatchGesture(gesture, null, null)

            if (result) {
                Log.d(TAG, "🎊 КЛИК ВЫПОЛНЕН УСПЕШНО в ($x, $y)")
            } else {
                Log.e(TAG, "💥 НЕ УДАЛОСЬ ВЫПОЛНИТЬ КЛИК в ($x, $y)")
            }

            result

        } catch (e: Exception) {
            Log.e(TAG, "🔥 ОШИБКА при выполнении клика: ${e.message}", e)
            false
        }
    }
}