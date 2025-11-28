package com.example.duelodetrazos.ui.join

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duelodetrazos.data.remote.ParseRepository
import kotlinx.coroutines.launch

class JoinViewModel(
    private val repository: ParseRepository
) : ViewModel() {

    private val _roomId = MutableLiveData<String>()
    val roomId: LiveData<String> get() = _roomId

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun joinRoom(code: String) {
        viewModelScope.launch {
            try {
                val id = repository.joinRoom(code)
                _roomId.value = id
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al unirse a la sala"
            }
        }
    }
}
