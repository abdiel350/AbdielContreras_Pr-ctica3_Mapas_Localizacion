package es.ua.eps.raw_filmoteca

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class MainMenuSettings : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu_settings)
        supportActionBar?.title = "Configuración"

        val etRadio = findViewById<EditText>(R.id.etRadio)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarAjustes)

        //  Lee el valor actual guardado (por defecto 500)
        val sharedPref = getSharedPreferences("FilmotecaPrefs", Context.MODE_PRIVATE)
        val radioActual = sharedPref.getFloat("radio_geocerca", 500f)
        etRadio.setText(radioActual.toInt().toString())

        //  Guardar el nuevo valor al pulsar el botón guardar
        btnGuardar.setOnClickListener {
            val nuevoRadio = etRadio.text.toString().toFloatOrNull() ?: 500f

            with (sharedPref.edit()) {
                putFloat("radio_geocerca", nuevoRadio)
                apply()
            }

            Toast.makeText(this, "Ajustes guardados: $nuevoRadio metros", Toast.LENGTH_SHORT).show()
            finish() // Volver atrás
        }
    }
}