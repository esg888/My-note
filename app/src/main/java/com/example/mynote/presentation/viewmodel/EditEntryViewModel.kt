package com.example.mynote.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynote.data.local.DiaryEntry
import com.example.mynote.domain.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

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
            val entry = repository.getEntryById(id)
            entry?.let {
                currentId = it.id
                _title.value = it.title
                _content.value = it.content
            }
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


}