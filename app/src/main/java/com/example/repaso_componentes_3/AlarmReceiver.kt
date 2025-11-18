package com.example.repaso_componentes_3

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AlarmReceiver : BroadcastReceiver(){
    override fun onReceive(context: Context?, intent: Intent?) {

        // Obtener el nombre que viene del Intent
        val nombre = intent?.getStringExtra("nombre") ?: "Alguien"

        Toast.makeText(
            context,
            "¡Hoy es el cumpleaños de $nombre!",
            Toast.LENGTH_LONG
        ).show()

    }

}