package com.example.duelodetrazos.ui.result

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.R

class ResultFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvWinner = view.findViewById<TextView>(R.id.tvWinner)
        val tvFinalScore = view.findViewById<TextView>(R.id.tvFinalScore)
        val btnToHistory = view.findViewById<Button>(R.id.btnToHistory)
        val btnReplay = view.findViewById<Button>(R.id.btnReplay)


        val winner = arguments?.getString("winner") ?: "?"
        val finalScoreText = arguments?.getString("finalScoreText") ?: ""

        tvWinner.text = "Ganador: $winner"
        tvFinalScore.text = finalScoreText

        btnToHistory.setOnClickListener {
            findNavController().navigate(R.id.action_resultFragment_to_historyFragment)
        }

        btnReplay.setOnClickListener {
            findNavController().navigate(R.id.action_resultFragment_to_joinFragment)
        }

    }
}
