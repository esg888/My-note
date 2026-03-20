package com.example.mynote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uri: Uri? = intent.data
        if (uri != null && uri.toString().startsWith("com.example.mynote://auth")) {
            val code = uri.getQueryParameter("code")
            if (code != null) {
                // Отправляем код в главную Activity или ViewModel через Intent
                val resultIntent = Intent(this, MainActivity::class.java).apply {
                    putExtra("auth_code", code)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(resultIntent)
            } else {
                // Ошибка
                startActivity(Intent(this, MainActivity::class.java))
            }
        } else {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }
}