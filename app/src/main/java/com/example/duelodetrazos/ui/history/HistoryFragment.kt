package com.example.duelodetrazos.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.App
import com.example.duelodetrazos.R
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvHistory = view.findViewById<TextView>(R.id.tvHistory)
        val btnBackToJoin = view.findViewById<Button>(R.id.btnBackToJoin)

        val dao = App.database.gameResultDao()
        val df = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

        // Cargar historial
        lifecycleScope.launch {
            dao.getAll().collectLatest { list ->
                val text = buildString {
                    list.forEach { r ->
                        append("Fecha: ${df.format(Date(r.dateMillis))}\n")
                        append("Sala: ${r.roomCode}\n")
                        append("${r.playerLocal}: ${r.scoreLocal}  vs  ${r.playerRemote}: ${r.scoreRemote}\n")
                        append("Ganador: ${r.winner}\n\n")
                    }
                }
                tvHistory.text = text.ifEmpty { "Sin partidas guardadas" }
            }
        }

        // BOTÓN NUEVA PARTIDA
        btnBackToJoin.setOnClickListener {
            findNavController().navigate(R.id.action_historyFragment_to_joinFragment)
        }
    }
}
