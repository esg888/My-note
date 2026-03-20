package com.example.mynote.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynote.data.local.DiaryEntry
import com.example.mynote.domain.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllEntries().collect { list ->
                _entries.value = list
            }
        }
    }
}

class EditEntryViewModel(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title

    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content

    private var currentId: Long? = null

    fun updateTitle(newTitle: String) {
        _title.value = newTitle
    }

    fun updateContent(newContent: String) {
        _content.value = newContent
    }

    fun loadEntry(id: Long) {
        viewModelScope.launch {
            // Здесь нужно будет получать запись из репозитория по id
            // Для простоты пока оставим заглушку
        }
    }

    fun saveEntry() {
        viewModelScope.launch {
            val entry = DiaryEntry(
                id = currentId ?: 0,
                title = _title.value,
                content = _content.value,
                timestamp = System.currentTimeMillis(),
                synced = false
            )
            if (currentId == null) {
                repository.insertEntry(entry)
            } else {
                repository.updateEntry(entry)
            }
        }
    }

    fun reset() {
        _title.value = ""
        _content.value = ""
        currentId = null
    }

    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized

    fun setAuthorized(value: Boolean) {
        _isAuthorized.value = value
    }

    fun startAuth(context: Context) {
        val clientId = "43637a7757b948d0a71b453e0a4301eb"
        val redirectUri = "com.example.mynote://auth"
        val authUrl = "https://oauth.yandex.ru/authorize?response_type=code&client_id=$clientId&redirect_uri=${Uri.encode(redirectUri)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl))
        context.startActivity(intent)
    }
}