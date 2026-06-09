package es.ua.eps.raw_filmoteca

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)

        if (geofencingEvent != null && geofencingEvent.hasError()) {
            return
        }

        // Verificar si el usuario ha ENTRADO en la zona
        val transitionType = geofencingEvent?.geofenceTransition
        if (transitionType == Geofence.GEOFENCE_TRANSITION_ENTER) {

            // Obtener el título de la película que disparó el aviso
            val triggeringGeofences = geofencingEvent.triggeringGeofences
            val filmTitle = triggeringGeofences?.get(0)?.requestId ?: "Película cercana"

            // Lanzar la notificación visual
            enviarNotificacion(context, filmTitle)
        }
    }

    private fun enviarNotificacion(context: Context, filmTitle: String) {
        val channelId = "GEOFENCE_CHANNEL"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Avisos de Rodaje",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.inicio)
            .setContentTitle("¡Lugar de rodaje cercano!")
            .setContentText("Estás cerca de donde se rodó: $filmTitle")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2, notification)
    }
}