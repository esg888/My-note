package com.example.mynote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.mynote.data.local.AppDatabase
import com.example.mynote.data.remote.OAuthClient
import com.example.mynote.domain.DiaryRepository
import com.example.mynote.domain.DiskRepository
import com.example.mynote.domain.SyncManager
import com.example.mynote.presentation.screens.EditEntryScreen
import com.example.mynote.presentation.screens.MainScreen
import com.example.mynote.presentation.viewmodel.EditEntryViewModel
import com.example.mynote.presentation.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository: DiaryRepository by lazy {
        val db = AppDatabase.getInstance(this)
        DiaryRepository(db.diaryEntryDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val authCode = intent.getStringExtra("auth_code")
        if (authCode != null) {
            lifecycleScope.launch {
                exchangeCodeForToken(authCode)
            }
        }

        setContent {
            MaterialTheme {
                val mainViewModel: MainViewModel = viewModel(factory = MainViewModelFactory(repository))
                val editViewModel: EditEntryViewModel = viewModel(factory = EditEntryViewModelFactory(repository))

                var currentScreen by remember { mutableStateOf<Screen>(Screen.Main) }
                var selectedEntryId by remember { mutableStateOf<Long?>(null) }

                when (currentScreen) {
                    Screen.Main -> {
                        MainScreen(
                            viewModel = mainViewModel,
                            onNavigateToEdit = { id ->
                                selectedEntryId = id
                                currentScreen = Screen.Edit
                            },
                            onAuthClick = { startAuth() }   // добавлено
                        )
                    }
                    Screen.Edit -> {
                        EditEntryScreen(
                            entryId = selectedEntryId,
                            viewModel = editViewModel,
                            onSave = { currentScreen = Screen.Main }
                        )
                    }
                }
            }
        }
    }

    // Функция для запуска авторизации через Яндекс
    private fun startAuth() {
        val clientId = "43637a7757b948d0a71b453e0a4301eb"        // ⚠️ замените на реальный ClientID
        val redirectUri = "com.example.mynote://auth"
        val authUrl = "https://oauth.yandex.ru/authorize?response_type=code&client_id=$clientId&redirect_uri=${Uri.encode(redirectUri)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl))
        startActivity(intent)
    }

    private suspend fun exchangeCodeForToken(code: String) {
        val clientId = "43637a7757b948d0a71b453e0a4301eb"        // ⚠️ замените на реальный ClientID
        val clientSecret = "c259854a9fec4a44ac6c8376360cd00a" // ⚠️ замените на реальный Client secret
        val api = OAuthClient.create()
        val response = api.getToken("authorization_code", code, clientId, clientSecret)
        if (response.isSuccessful) {
            val token = response.body()?.access_token
            token?.let {
                saveToken(it)
                val diskRepo = DiskRepository(it)
                val syncManager = SyncManager(repository, diskRepo)
                syncManager.sync()
            }
        } else {
            // Обработка ошибки (например, показать Toast)
        }
    }

    private fun saveToken(token: String) {
        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        val sharedPreferences = EncryptedSharedPreferences.create(
            this,
            "auth_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        sharedPreferences.edit().putString("yandex_token", token).apply()
    }
}

class MainViewModelFactory(private val repository: DiaryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class EditEntryViewModelFactory(private val repository: DiaryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditEntryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EditEntryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

sealed class Screen {
    object Main : Screen()
    object Edit : Screen()
}