package com.example.ozonauto

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Toast
import android.provider.Settings

class MainActivity : AppCompatActivity() {

    private val TAG = "OzonAuto"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Log.d(TAG, "🚀 MainActivity создана")

        val button = findViewById<Button>(R.id.button)
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
        button.setOnClickListener {
            Log.d(TAG, "🟡 Кнопка нажата")

            try {
                val packageName = "ru.ozon.hire"
                Log.d(TAG, "🔍 Пытаюсь открыть приложение: $packageName")

                val intent = packageManager.getLaunchIntentForPackage(packageName)

                if (intent != null && intent.resolveActivity(packageManager) != null) {
                    Log.d(TAG, "✅ Intent создан успешно")
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                    Toast.makeText(this, "Ozon Job открывается...", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "📱 Приложение Ozon Job запускается")

                    // Пробуем несколько кликов с разными координатами и задержками
                    Handler(Looper.getMainLooper()).postDelayed({
                        Log.d(TAG, "⏰ Задержка завершена, проверяем сервис...")

                        if (ClickService.isServiceConnected()) {
                            Log.d(TAG, "✅ Сервис подключен, начинаем клики")
                            performMultipleClicks()
                        } else {
                            Log.e(TAG, "❌ Сервис НЕ подключен")
                            Toast.makeText(this, "Сервис недоступен", Toast.LENGTH_SHORT).show()
                        }
                    }, 4000)

                } else {
                    Log.e(TAG, "❌ Не удалось создать intent для $packageName")
                    Toast.makeText(this, "Не удалось открыть Ozon Job", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "💥 Ошибка при открытии приложения: ${e.message}", e)
                Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performMultipleClicks() {
        Log.d(TAG, "🎯 Начинаем выполнение кликов")

        val displayMetrics = resources.displayMetrics
        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels

        Log.d(TAG, "📏 Размер экрана: ${width}x${height}")

        // Разные точки для клика в правом верхнем углу
        val clickPoints = listOf(
            Pair(width - 50, 50) to "Близко к углу",
            Pair(width - 100, 100) to "Подальше от угла",
            Pair(width - 150, 150) to "Еще дальше",
            Pair(width - 50, 150) to "Право-центр сверху",
            Pair(width - 150, 50) to "Верх-центр справа"
        )

        var clickCount = 0

        clickPoints.forEach { (point, description) ->
            Handler(Looper.getMainLooper()).postDelayed({
                clickCount++
                Log.d(TAG, "🖱️ Попытка клика $clickCount: (${point.first}, ${point.second}) - $description")

                val success = ClickService.clickAtPoint(point.first, point.second)

                if (success) {
                    Log.d(TAG, "✅ Клик $clickCount УСПЕШЕН в (${point.first}, ${point.second})")
                    Toast.makeText(this, "✅ Клик $clickCount выполнен", Toast.LENGTH_SHORT).show()
                } else {
                    Log.e(TAG, "❌ Клик $clickCount НЕ УДАЛСЯ в (${point.first}, ${point.second})")
                    Toast.makeText(this, "❌ Клик $clickCount не удался", Toast.LENGTH_SHORT).show()
                }

            }, clickCount * 1000L) // Каждый следующий клик через 1 секунду
        }

        Log.d(TAG, "📋 Запланировано ${clickPoints.size} кликов")
    }
}