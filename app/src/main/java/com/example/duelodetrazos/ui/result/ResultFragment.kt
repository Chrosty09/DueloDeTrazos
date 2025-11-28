package com.example.duelodetrazos.ui.result

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.R

class ResultFragment : Fragment(R.layout.fragment_result) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvWinner = view.findViewById<TextView>(R.id.tvWinner)
        val tvFinalScore = view.findViewById<TextView>(R.id.tvFinalScore)
        val btnToHistory = view.findViewById<Button>(R.id.btnToHistory)

        val champion = arguments?.getString("champion").orEmpty()
        val scoreText = arguments?.getString("scoreText").orEmpty()

        tvWinner.text = "Ganador: $champion"
        tvFinalScore.text = "Marcador: $scoreText"

        btnToHistory.setOnClickListener {
            findNavController().navigate(R.id.action_resultFragment_to_historyFragment)
        }
    }
}
