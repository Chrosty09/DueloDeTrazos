package com.example.duelodetrazos.ui.game

import android.content.res.Resources
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.App
import com.example.duelodetrazos.R
import com.example.duelodetrazos.data.local.GameResultEntity
import com.example.duelodetrazos.data.model.SpawnPayload
import com.example.duelodetrazos.data.remote.LiveQueryManager
import com.example.duelodetrazos.data.remote.ParseRepository
import com.parse.ParseCloud
import kotlinx.coroutines.launch

class GameFragment : Fragment() {

    private val parseRepo = ParseRepository()

    private lateinit var tvInfo: TextView
    private lateinit var tvScore: TextView
    private lateinit var tvRound: TextView
    private lateinit var targetView: TargetView

    private lateinit var roomId: String
    private lateinit var roomCode: String
    private lateinit var playerName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            roomId = it.getString("roomId") ?: ""
            roomCode = it.getString("roomCode") ?: ""
            playerName = it.getString("playerName") ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_game, container, false)
        tvInfo = view.findViewById(R.id.tvInfo)
        tvScore = view.findViewById(R.id.tvScore)
        tvRound = view.findViewById(R.id.tvRound)
        targetView = view.findViewById(R.id.targetView)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvInfo.text = "Sala: $roomCode | Jugador: $playerName"

        // -------------------------------------------
        // 1. ENVIAR EL TAMAÑO REAL DE PANTALLA AL SERVIDOR
        // -------------------------------------------
        val display = Resources.getSystem().displayMetrics
        val w = display.widthPixels
        val h = display.heightPixels

        lifecycleScope.launch {
            try {
                ParseCloud.callFunction<String>(
                    "setRoomSize",
                    mapOf("roomId" to roomId, "width" to w, "height" to h)
                )
            } catch (_: Exception) { }
        }

        // -------------------------------------------
        // 2. CARGAR ESTADO ACTUAL (SPAWN + SCORE) PARA JUGADORES QUE ENTRAN TARDE
        // -------------------------------------------
        lifecycleScope.launch {
            try {
                val state = parseRepo.getRoomState(roomId)

                // Mostrar spawn actual si existe
                state.spawn?.let { targetView.setSpawn(it) }

                // Mostrar score inicial
                val initialScoreText = state.score.entries.joinToString("   ") { (n, s) -> "$n: $s" }
                tvScore.text = initialScoreText

                tvRound.text = "Ronda ${state.round} / ${state.maxRounds}"

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // -------------------------------------------
        // 3. CUANDO SE TOCA EL OBJETIVO → hitTarget()
        // -------------------------------------------
        targetView.onTargetHit = { spawn ->
            lifecycleScope.launch {
                try {
                    parseRepo.hitTarget(roomId, spawn.spawnId, playerName)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // -------------------------------------------
        // 4. SUSCRIPCIÓN A EVENTOS LIVEQUERY
        // -------------------------------------------
        LiveQueryManager.subscribeToRoomEvents(
            roomId = roomId,
            onSpawn = { payload ->
                requireActivity().runOnUiThread { handleSpawn(payload) }
            },
            onScore = { payload ->
                requireActivity().runOnUiThread { handleScore(payload) }
            },
            onEnd = { payload ->
                requireActivity().runOnUiThread { handleEnd(payload) }
            }
        )
    }

    // -------------------------------------------
    // MANEJO DE EVENTOS
    // -------------------------------------------
    private fun handleSpawn(payload: Map<String, Any>) {
        val spawn = SpawnPayload(
            spawnId = payload["spawnId"].toString(),
            cx = (payload["cx"] as Number).toFloat(),
            cy = (payload["cy"] as Number).toFloat(),
            r = (payload["r"] as Number).toFloat(),
            ttlMs = (payload["ttlMs"] as Number).toLong()
        )
        targetView.setSpawn(spawn)
    }

    private fun handleScore(payload: Map<String, Any>) {
        @Suppress("UNCHECKED_CAST")
        val scoresRaw = payload["score"] as Map<*, *>
        val scoreMap = scoresRaw.mapKeys { it.key.toString() }
            .mapValues { (it.value as Number).toInt() }

        val round = (payload["round"] as Number).toInt()
        val maxRounds = (payload["maxRounds"] as Number).toInt()

        val scoreText = scoreMap.entries.joinToString("   ") { (name, pts) -> "$name: $pts" }

        tvScore.text = scoreText
        tvRound.text = "Ronda $round / $maxRounds"
    }

    private fun handleEnd(payload: Map<String, Any>) {
        val champion = payload["champion"].toString()

        @Suppress("UNCHECKED_CAST")
        val scoresRaw = payload["score"] as Map<*, *>
        val scores = scoresRaw.mapKeys { it.key.toString() }
            .mapValues { (it.value as Number).toInt() }

        // Determinar rival
        val remoteEntry = scores.entries.firstOrNull { it.key != playerName }
        val remoteName = remoteEntry?.key ?: "Rival"
        val remoteScore = remoteEntry?.value ?: 0
        val localScore = scores[playerName] ?: 0

        // Guardar en ROOM
        lifecycleScope.launch {
            App.database.gameResultDao().insert(
                GameResultEntity(
                    dateMillis = System.currentTimeMillis(),
                    roomCode = roomCode,
                    playerLocal = playerName,
                    playerRemote = remoteName,
                    scoreLocal = localScore,
                    scoreRemote = remoteScore,
                    winner = champion
                )
            )
        }

        val scoreText = scores.entries.joinToString("   ") { (n, s) -> "$n: $s" }

        val bundle = bundleOf(
            "winner" to champion,
            "finalScoreText" to scoreText
        )

        findNavController().navigate(
            R.id.action_gameFragment_to_resultFragment,
            bundle
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        LiveQueryManager.unsubscribeFromRoomEvents()
    }

}
