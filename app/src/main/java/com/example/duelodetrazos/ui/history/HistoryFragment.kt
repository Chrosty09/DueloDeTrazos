package com.example.duelodetrazos.ui.history

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.duelodetrazos.App
import com.example.duelodetrazos.R
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : Fragment(R.layout.fragment_history) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvHistory = view.findViewById<TextView>(R.id.tvHistory)

        viewLifecycleOwner.lifecycleScope.launch {
            App.database.gameResultDao().getAll().collectLatest { list ->
                val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                val text = buildString {
                    if (list.isEmpty()) {
                        append("Sin partidas todavía")
                    } else {
                        list.forEach {
                            append(
                                buildString {
                                    append("${sdf.format(Date(it.dateMillis))} ")
                                    append("Sala ${it.roomCode} | ")
                                    append("${it.playerLocal} ${it.scoreLocal} - ")
                                    append("${it.scoreRemote} ${it.playerRemote} | ")
                                    append("Ganador: ${it.winner}\n")
                                }
                            )
                        }
                    }
                }
                tvHistory.text = text
            }
        }
    }
}
