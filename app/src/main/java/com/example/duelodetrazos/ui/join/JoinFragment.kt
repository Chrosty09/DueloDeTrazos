package com.example.duelodetrazos.ui.join

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.R
import com.example.duelodetrazos.data.remote.ParseRepository

class JoinFragment : Fragment(R.layout.fragment_join) {

    private val viewModel: JoinViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(
                modelClass: Class<T>
            ): T {
                val repo = ParseRepository()
                @Suppress("UNCHECKED_CAST")
                return JoinViewModel(repo) as T
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etPlayerName = view.findViewById<EditText>(R.id.etPlayerName)
        val etRoomCode = view.findViewById<EditText>(R.id.etRoomCode)
        val btnJoin = view.findViewById<Button>(R.id.btnJoin)

        btnJoin.setOnClickListener {
            val name = etPlayerName.text.toString().trim()
            val code = etRoomCode.text.toString().trim()
            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(requireContext(), "Llena ambos campos", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.joinRoom(code)
            }
        }

        viewModel.roomId.observe(viewLifecycleOwner) { roomId ->
            val name = etPlayerName.text.toString().trim()
            val code = etRoomCode.text.toString().trim()
            val bundle = Bundle().apply {
                putString("roomId", roomId)
                putString("playerName", name)
                putString("roomCode", code)
            }
            findNavController().navigate(R.id.action_joinFragment_to_gameFragment, bundle)
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
