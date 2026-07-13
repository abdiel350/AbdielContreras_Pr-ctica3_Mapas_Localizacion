package es.ua.eps.raw_filmoteca

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import es.ua.eps.raw_filmoteca.data.Film
import es.ua.eps.raw_filmoteca.data.FilmDataSource
import es.ua.eps.raw_filmoteca.databinding.ActivityFilmDataBinding
import es.ua.eps.raw_filmoteca.tools.OnTaskCompleted
import es.ua.eps.raw_filmoteca.tools.TaskRunner

class FilmDataActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FILM_ID = "EXTRA_FILM_ID"
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    private lateinit var bindings: ActivityFilmDataBinding
    private lateinit var geofencingClient: GeofencingClient
    private var index = -1
    private var currentFilm: Film? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initUI()

        // Inicializar el cliente de Geocercas
        geofencingClient = LocationServices.getGeofencingClient(this)

        index = intent.getIntExtra(EXTRA_FILM_ID, -1)
        loadMovieData(index)
    }

    private fun initUI() {
        bindings = ActivityFilmDataBinding.inflate(layoutInflater)
        setContentView(bindings.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    private fun loadMovieData(index: Int) {
        if (index != -1) {
            currentFilm = FilmDataSource.films[index]
            val film = currentFilm!!

            // Gestión de Imagen (Existente)
            when {
                film.image != null -> bindings.imgCover.setImageBitmap(film.image)
                film.imageResId != 0 -> bindings.imgCover.setImageResource(film.imageResId)
                film.imageUrl != null -> {
                    TaskRunner.doInBackground(bindings.imgCover, film.imageUrl, object : OnTaskCompleted {
                        override fun onTaskCompleted(result: Bitmap?) {
                            film.image = result
                        }
                    })
                }
            }

            // Datos de texto (Existente)
            bindings.movieTitle.text = film.title
            bindings.tvDirector.text = film.director
            bindings.tvYear.text = film.year.toString()
            bindings.tvComments.text = film.comments

            // --- LÓGICA PRÁCTICA 3 ---

            // Mostrar coordenadas si existen en el modelo
            bindings.tvCoords.text = "Lat: ${film.lat} / Lon: ${film.lon}"

            // Botón Ver Mapa
            bindings.btnVerMapa.setOnClickListener {
                val intent = Intent(this, MapsActivity::class.java).apply {
                    putExtra("LAT", film.lat)
                    putExtra("LON", film.lon)
                    putExtra("TITLE", film.title)
                    putExtra("DIRECTOR", film.director)
                    putExtra("YEAR", film.year)

                    //Director y Año en el contenido
                    val infoParaElMapa = "Director: ${film.director} | Año: ${film.year}"
                    putExtra("SNIPPET", infoParaElMapa)
                }
                startActivity(intent)
            }

            updateGeofenceButtons(film)

            // Botón Añadir Geocerca
            bindings.btnAddGeofence.setOnClickListener {
                if (checkLocationPermissions()) {
                    addGeofence(film)
                } else {
                    requestLocationPermissions()
                }
            }

            // Botón Eliminar Geocerca
            bindings.btnRemoveGeofence.setOnClickListener {
                removeGeofence(film)
            }
        }
    }

    // --- FUNCIONES DE GEOCERCADO ---

    private fun addGeofence(film: Film) {
        if (film.lat == 0.0 && film.lon == 0.0) {
            Toast.makeText(this, "Coordenadas no válidas para geocerca", Toast.LENGTH_SHORT).show()
            return
        }

        // LEER EL RADIO DE AJUSTES
        val sharedPref = getSharedPreferences("FilmotecaPrefs", Context.MODE_PRIVATE)
        val radioConfigurado = sharedPref.getFloat("radio_geocerca", 500f)

        // Creando el objeto Geofence
        val geofence = Geofence.Builder()
            .setRequestId(film.title ?: "film_geofence")
            .setCircularRegion(film.lat, film.lon, radioConfigurado) // <--- USAMOS EL RADIO DINÁMICO
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()


        // Creando la petición
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        // Configurar el Intent para el receptor
        val intent = Intent(this, GeofenceBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            else PendingIntent.FLAG_UPDATE_CURRENT
        )
          // Registrar en Google Play Services
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            geofencingClient.addGeofences(request, pendingIntent).run {
                addOnSuccessListener {
                 //  ESTADO Y BOTONES ACTUALIZANDO
                    film.isGeofenceActive = true
                    updateGeofenceButtons(film)
                    Toast.makeText(this@FilmDataActivity,"Aviso activado a ${radioConfigurado.toInt()} metros",Toast.LENGTH_SHORT).show()
                    Toast.makeText(this@FilmDataActivity, "Añadido geocercado para: ${film.title}", Toast.LENGTH_SHORT).show()
                }
                addOnFailureListener {
                    Toast.makeText(this@FilmDataActivity, "Error al añadir geocercado", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    //Función para eliminar Geocerca
    private fun removeGeofence(film: Film) {
        geofencingClient.removeGeofences(listOf(film.title)).run {
            addOnSuccessListener {
                // ACTUALIZACIÓN DE ESTADO Y BOTONES
                film.isGeofenceActive = false
                updateGeofenceButtons(film)
                Toast.makeText(this@FilmDataActivity, "Eliminado geocercado de: ${film.title}", Toast.LENGTH_SHORT).show()
            }
            addOnFailureListener {
                Toast.makeText(this@FilmDataActivity, "Error al eliminar aviso", Toast.LENGTH_SHORT).show()
            }
        }
    }

//Función auxiliar para la visibilidad de los botones
    private fun updateGeofenceButtons(film: Film) {
        if (film.isGeofenceActive) {
            bindings.btnAddGeofence.visibility = android.view.View.GONE
            bindings.btnRemoveGeofence.visibility = android.view.View.VISIBLE
        } else {
            bindings.btnAddGeofence.visibility = android.view.View.VISIBLE
            bindings.btnRemoveGeofence.visibility = android.view.View.GONE
        }
    }

    // --- GESTIÓN DE PERMISOS ---

    private fun checkLocationPermissions(): Boolean {
        val fineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        // En Android 10+ (API 29) es necesario el permiso de segundo plano para Geocercas
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val backgroundLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
            fineLocation && backgroundLocation
        } else {
            fineLocation
        }
    }

    private fun requestLocationPermissions() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        ActivityCompat.requestPermissions(this, permissions.toTypedArray(), LOCATION_PERMISSION_REQUEST_CODE)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                currentFilm?.let { addGeofence(it) }
            } else {
                Toast.makeText(this, "Se requiere permiso de ubicación para los avisos", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

}