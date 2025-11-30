package com.example.duelodetrazos.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duelodetrazos.data.model.EndPayload
import com.example.duelodetrazos.data.model.RoomStatePayload
import com.example.duelodetrazos.data.model.SpawnPayload
import com.example.duelodetrazos.data.remote.ParseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: ParseRepository,
    private val roomId: String,
    private val playerName: String,
    private val roomCode: String
) : ViewModel() {

    private val _currentSpawn = MutableStateFlow<SpawnPayload?>(null)
    val currentSpawn: StateFlow<SpawnPayload?> get() = _currentSpawn

    private val _score = MutableStateFlow<Map<String, Int>>(emptyMap())
    val score: StateFlow<Map<String, Int>> get() = _score

    private val _round = MutableStateFlow(0)
    val round: StateFlow<Int> get() = _round

    private val _maxRounds = MutableStateFlow(0)
    val maxRounds: StateFlow<Int> get() = _maxRounds

    private val _end = MutableStateFlow<EndPayload?>(null)
    val end: StateFlow<EndPayload?> get() = _end

    private var lastSpawnId: String? = null

    init {
        viewModelScope.launch { loadRoomState() }
        startPollingRoomState()
        startGame()
        startAutoSpawn()
    }

    private fun startGame() {
        viewModelScope.launch {
            try {
                repository.startGame(roomId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun startAutoSpawn() {
        viewModelScope.launch {
            while (_end.value == null) {
                try {
                    repository.spawnTarget(roomId)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(2000)
            }
        }
    }

    private suspend fun loadRoomState() {
        try {
            val snapshot = repository.getRoomState(roomId)
            applySnapshot(snapshot)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startPollingRoomState(pollIntervalMs: Long = 1000L) {
        viewModelScope.launch {
            while (isActive && _end.value == null) {
                try {
                    val snapshot = repository.getRoomState(roomId)
                    applySnapshot(snapshot)
                    if (snapshot.end != null) break
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(pollIntervalMs)
            }
        }
    }

    private fun applySnapshot(snapshot: RoomStatePayload) {
        if (snapshot.score != _score.value) {
            _score.value = snapshot.score
        }

        if (snapshot.round != _round.value) {
            _round.value = snapshot.round
        }

        if (snapshot.maxRounds != _maxRounds.value) {
            _maxRounds.value = snapshot.maxRounds
        }

        val incomingSpawnId = snapshot.spawn?.spawnId
        if (incomingSpawnId != null && incomingSpawnId != lastSpawnId) {
            lastSpawnId = incomingSpawnId
            _currentSpawn.value = snapshot.spawn
        } else if (snapshot.spawn == null && _currentSpawn.value != null) {
            lastSpawnId = null
            _currentSpawn.value = null
        }

        if (snapshot.end != null && _end.value == null) {
            _end.value = snapshot.end
        }
    }

    fun onCircleTapped() {
        val spawnId = lastSpawnId ?: return
        viewModelScope.launch {
            try {
                repository.hitTarget(roomId, spawnId, playerName)
            } catch (_: Exception) { }
        }
    }

    fun getRoomCode(): String = roomCode
    fun getPlayerName(): String = playerName
}
