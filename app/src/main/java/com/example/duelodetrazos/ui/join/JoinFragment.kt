package com.example.duelodetrazos.ui.join

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.duelodetrazos.R
import com.example.duelodetrazos.data.remote.ParseRepository
import kotlinx.coroutines.launch

class JoinFragment : Fragment() {

    private val parseRepo = ParseRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_join, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etPlayerName = view.findViewById<EditText>(R.id.etPlayerName)
        val etRoomCode = view.findViewById<EditText>(R.id.etRoomCode)
        val btnJoin = view.findViewById<Button>(R.id.btnJoin)
        val btnBack = view.findViewById<Button>(R.id.btnBackToJoin)


        btnJoin.setOnClickListener {

            val name = etPlayerName.text.toString().trim()
            val code = etRoomCode.text.toString().trim()

            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(requireContext(), "Completa los datos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    // AHORA enviamos name y code al backend 👇
                    val roomId = parseRepo.joinRoom(code, name)

                    // YA NO lanzamos spawnTarget() desde aquí.
                    // El backend generará el spawn automáticamente cuando corresponda.

                    val bundle = bundleOf(
                        "roomId" to roomId,
                        "roomCode" to code,
                        "playerName" to name
                    )

                    findNavController().navigate(
                        R.id.action_joinFragment_to_gameFragment,
                        bundle
                    )

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(
                        requireContext(),
                        "Error al unirse: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    }
}
