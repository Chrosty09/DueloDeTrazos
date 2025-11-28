package com.example.duelodetrazos

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity    // ✔ IMPORT CORRECTO

class MainActivity : AppCompatActivity() {        // ✔ LA CLASE CORRECTA

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)   // ✔ CORRECTO
    }
}
