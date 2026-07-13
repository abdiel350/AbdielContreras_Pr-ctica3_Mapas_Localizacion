package es.ua.eps.raw_filmoteca

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps) // layout de mapa
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        val lat = intent.getDoubleExtra("LAT", 0.0)
        val lon = intent.getDoubleExtra("LON", 0.0)
        val title = intent.getStringExtra("TITLE")
        val snippet = intent.getStringExtra("SNIPPET")

        val location = LatLng(lat, lon)

        // Guardamos el marcador en una variable para poder abrir la ventanita
        val marcador = googleMap.addMarker(
            MarkerOptions()
                .position(location)
                .title(title)
                .snippet(snippet)
        )

        // ESTO HACE QUE APAREZCA EL DIRECTOR Y AÑO AUTOMÁTICAMENTE
        marcador?.showInfoWindow()

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}