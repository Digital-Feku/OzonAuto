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
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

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

        Log.d(TAG, "MainActivity создана")

        val button = findViewById<Button>(R.id.button)
        button.setOnClickListener {
            Log.d(TAG, "Кнопка нажата")
                val packageName = "ru.ozon.hire"
                Log.d(TAG, "Пытаюсь открыть приложение: $packageName")

                val intent = packageManager.getLaunchIntentForPackage(packageName)

                if (intent != null && intent.resolveActivity(packageManager) != null) {
                    Log.d(TAG, "✅ Intent создан успешно")
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                    Toast.makeText(this, "Ozon Job открывается...", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Запуск ozon")

                } else {
                    Log.e(TAG, "Не удалось создать intent для $packageName")
                    Toast.makeText(this, "Не удалось открыть Ozon Job", Toast.LENGTH_LONG).show()
                }
        }
    }


    private fun showAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }
}