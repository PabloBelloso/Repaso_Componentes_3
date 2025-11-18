package com.example.repaso_componentes_3

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.repaso_componentes_3.databinding.ActivityMainBinding
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding : ActivityMainBinding // declaracion del binding

    // declaracion de variables para la fecha
    private var diaSeleccionado : Int = 0
    private var mesSeleccionado : Int = 0
    private var anioSeleccionado : Int = 0

    // declarcion variables para la hora
    private var horaSeleccionada : Int = 0
    private var minutosSeleccionada : Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // listener para la hora
        binding.buttonHora.setOnClickListener {
            TimePickerDialog(
                this, // contexto
                {_,hora,minutos ->
                    // Este código se ejecuta cuando el usuario selecciona
                    horaSeleccionada = hora
                    minutosSeleccionada = minutos
                    // Actualizar el texto del botón
                    binding.buttonHora.text = "$hora:$minutos"
                },
                12, // por defecto
                0, // por defecto
                true).show() // le especifico el formato de las 24 horas
        }

        // listener para la hora
        binding.buttonFecha.setOnClickListener { DatePickerDialog(this,{_,anio,mes,dia ->
            // Este código se ejecuta cuando el usuario selecciona
            diaSeleccionado = dia
            mesSeleccionado = mes
            anioSeleccionado = anio
            // actualizar el texto del boton
            binding.buttonFecha.text = "$dia/${mes + 1}/$anio" // OJO en el DataPicker los meses van del 0 al 11 necesitamos sumar uno para el mes correcto
        },
            2015, // por defecto
            0, // por defecto
            1).show() // por defecto


            // guardar alarma
            binding.buttonGuardar.setOnClickListener { val nombre = binding.editTextNombre.text.toString()
                // verificaion del nombre, fecha y hora
                if(nombre.isEmpty()){
                    Toast.makeText(this, "Introduce un nombre", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener // me vuelve a lanzar la llamada al boton
                }
                if (anioSeleccionado == 0){
                    Toast.makeText(this,"Selecciona una fecha", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }


                // instanciamos nuesto AlarmManager
                val alarmManager = getSystemService(AlarmManager::class.java)

                // Creamos el calendario
                 val calendar = Calendar.getInstance().apply{

                     // la fecha concreta
                     set(Calendar.YEAR, anioSeleccionado)
                     set(Calendar.MONTH, mesSeleccionado)
                     set(Calendar.DAY_OF_MONTH, diaSeleccionado)

                     // la hora concreta
                     set(Calendar.HOUR_OF_DAY, horaSeleccionada)
                     set(Calendar.MINUTE, minutosSeleccionada)
                     set(Calendar.SECOND, 0)
                 }

                // Crear intent hacia el AlarmReceiver con el nombre del cumpleañero
                val intent = Intent(this, AlarmReceiver::class.java)
                intent.putExtra("nombre",nombre)

                // Crear PendingIntent
                val pendingIntent = PendingIntent.getBroadcast(this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            calendar.timeInMillis,
                            pendingIntent
                        )
                        Toast.makeText(this, "Alarma programada para $nombre", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Necesitas conceder permiso de alarmas", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    Toast.makeText(this, "Alarma programada para $nombre", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}