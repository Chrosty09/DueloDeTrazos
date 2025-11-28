package com.example.duelodetrazos.ui.game

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.App
import com.example.duelodetrazos.R
import com.example.duelodetrazos.data.local.GameResultEntity
import com.example.duelodetrazos.data.remote.ParseRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GameFragment : Fragment(R.layout.fragment_game) {

    private lateinit var roomId: String
    private lateinit var playerName: String
    private lateinit var roomCode: String

    private lateinit var viewModel: GameViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            roomId = it.getString("roomId").orEmpty()
            playerName = it.getString("playerName").orEmpty()
            roomCode = it.getString("roomCode").orEmpty()
        }

        val repo = ParseRepository()
        val factory = object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return GameViewModel(repo, roomId, playerName, roomCode) as T
            }
        }
        viewModel = ViewModelProvider(this, factory)[GameViewModel::class.java]
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvInfo = view.findViewById<TextView>(R.id.tvInfo)
        val tvScore = view.findViewById<TextView>(R.id.tvScore)
        val tvRound = view.findViewById<TextView>(R.id.tvRound)
        val targetView = view.findViewById<TargetView>(R.id.targetView)

        tvInfo.text = "Sala: $roomCode | Jugador: $playerName"

        targetView.onHitListener = {
            viewModel.onCircleTapped()
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.currentSpawn.collectLatest { spawn ->
                targetView.updateTarget(spawn)
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.score.collectLatest { score ->
                tvScore.text = if (score.isEmpty()) {
                    "Marcador: 0 - 0"
                } else {
                    "Marcador: " + score.entries.joinToString(" | ") { "${it.key}: ${it.value}" }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.round.collectLatest { rnd ->
                val max = viewModel.maxRounds.value
                tvRound.text = "Ronda $rnd / $max"
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.end.collectLatest { end ->
                if (end != null) {
                    guardarHistorialYNavegar(end)
                }
            }
        }
    }

    private fun guardarHistorialYNavegar(end: com.example.duelodetrazos.data.model.EndPayload) {
        val scores = end.score
        val sorted = scores.entries.sortedByDescending { it.value }
        val winner = end.champion

        val localScore = scores[playerName] ?: 0
        val rivalEntry = sorted.firstOrNull { it.key != playerName }
        val remoteScore = rivalEntry?.value ?: 0
        val remoteName = rivalEntry?.key ?: "Rival"

        viewLifecycleOwner.lifecycleScope.launch {
            App.database.gameResultDao().insert(
                GameResultEntity(
                    dateMillis = System.currentTimeMillis(),
                    roomCode = roomCode,
                    playerLocal = playerName,
                    playerRemote = remoteName,
                    scoreLocal = localScore,
                    scoreRemote = remoteScore,
                    winner = winner
                )
            )
            val bundle = Bundle().apply {
                putString("champion", winner)
                putString(
                    "scoreText",
                    scores.entries.joinToString(" | ") { "${it.key}: ${it.value}" }
                )
            }
            findNavController().navigate(R.id.action_gameFragment_to_resultFragment, bundle)
        }
    }
}
