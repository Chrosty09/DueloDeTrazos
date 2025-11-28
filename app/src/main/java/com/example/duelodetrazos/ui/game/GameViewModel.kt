package com.example.duelodetrazos.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.duelodetrazos.data.model.EndPayload
import com.example.duelodetrazos.data.model.EventType
import com.example.duelodetrazos.data.model.SpawnPayload
import com.example.duelodetrazos.data.remote.ParseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
        // 1. Cargar estado inicial antes de iniciar
        loadInitialRoomState()

        // 2. Escuchar eventos del servidor
        subscribeToEvents()

        // 3. Iniciar la partida en el servidor
        startGame()

        // 4. Iniciar generación automática de targets
        startAutoSpawn()
    }

    // ------------------------------
    //  INICIAR PARTIDA
    // ------------------------------
    private fun startGame() {
        viewModelScope.launch {
            try {
                repository.startGame(roomId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ------------------------------
    //  GENERAR TARGETS cada 2s
    // ------------------------------
    private fun startAutoSpawn() {
        viewModelScope.launch {
            while (_end.value == null) {  // mientras no haya ganador
                try {
                    repository.spawnTarget(roomId)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(2000)
            }
        }
    }

    // ------------------------------
    //  ESTADO INICIAL DE LA SALA
    // ------------------------------
    private fun loadInitialRoomState() {
        viewModelScope.launch {
            val (serverScore, lastSpawn) = repository.getRoomState(roomId)

            _score.value = serverScore

            lastSpawn?.let {
                lastSpawnId = it.spawnId
                _currentSpawn.value = it
            }
        }
    }

    // ------------------------------
    //  ESCUCHAR EVENTOS DEL SERVIDOR
    // ------------------------------
    private fun subscribeToEvents() {
        viewModelScope.launch {
            repository.subscribeToEvents(roomId).collect { event ->

                when (event.type) {

                    EventType.START -> {
                        _round.value = 1
                    }

                    EventType.SPAWN -> {
                        event.spawn?.let {
                            lastSpawnId = it.spawnId
                            _currentSpawn.value = it
                        }
                    }

                    EventType.SCORE -> {
                        event.score?.let {
                            _score.value = it.score
                            _round.value = it.round
                            _maxRounds.value = it.maxRounds
                        }
                    }

                    EventType.END -> {
                        event.end?.let {
                            _end.value = it
                        }
                    }
                }
            }
        }
    }

    // ------------------------------
    //  CUANDO TOCAS EL CÍRCULO
    // ------------------------------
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
