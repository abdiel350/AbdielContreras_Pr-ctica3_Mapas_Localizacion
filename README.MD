# Práctica Tema 3 - Servicios de las Plataformas Móviles, servicios de mapas y localización 

PARTE 1: INTEGRACIÓN DEL SERVICIO DE MAPAS

 - Reestructuración de la Entidad de Datos
  
 - Para soportar la nueva funcionalidad, se ha modificado la clase Film y el orquestador FilmDataSource. 

 - Clase Film: Se han incorporado propiedades de precisión de punto flotante (Double) para representar la latitud y longitud. Asimismo, se ha añadido la propiedad booleana isGeofenceActive para persistir el estado de la monitorización en cada objeto.

 - FilmDataSource: El orquestador de datos ahora inicializa cada registro con sus coordenadas específicas, permitiendo una transición fluida hacia la capa visual.

 *** Implementación de MapsActivity  y Google Maps SDK ***

Se ha desarrollado una actividad dedicada que integra el Google Maps SDK. Las principales características incluyen:

    Geolocalización del Rodaje: La actividad recibe las coordenadas mediante Intents y sitúa un marcador dinámico en el punto exacto de grabación.

    InfoWindow Personalizada: Cumpliendo con el requerimiento técnico, se ha configurado el marcador para que, al ser pulsado, despliegue una ventana de información que muestra jerárquicamente el Título de la película y un snippet detallado con el Director y el Año de estreno.

    Control de Cámara: El mapa implementa un auto-zoom de nivel 15 al iniciar para garantizar que el usuario tenga contexto visual inmediato del área de rodaje.

PARTE 2: SISTEMA DE LOCALIZACIÓN Y GEOFENCING
 
 Arquitectura de Geocercado

Se ha implementado un sistema de monitorización de perímetros utilizando GeofencingClient. El sistema está configurado para:

    Radio de Acción: Un radio dinámico (por defecto 500 metros) que supervisa la posición del usuario en segundo plano.

    Gestión de Transiciones: El motor de localización detecta el evento GEOFENCE_TRANSITION_ENTER, garantizando que el usuario sea notificado en el momento exacto de la entrada al perímetro.

   Interfaz de Usuario Reactiva y Dinámica

  En la pantalla de edición (FilmDataActivity), se ha sustituido el diseño estático por una UI de estados:

    Botón Añadir Geocercado (Verde): Aparece cuando la película no está siendo monitorizada. Su activación registra la geocerca en Google Play Services.

    Botón Eliminar Geocercado (Rojo): Aparece automáticamente si el sistema detecta que el aviso ya está activo, permitiendo la eliminación selectiva de la geocerca mediante removeGeofences para optimizar el consumo energético del dispositivo.

  Procesamiento en Segundo Plano

 Se ha desarrollado el GeofenceBroadcastReceiver, un componente que actúa de forma independiente al ciclo de vida de la interfaz. Este componente intercepta los eventos de ubicación y dispara una notificación al sistema con importancia alta, incluyendo el título de la película detectada.

[EXTRAS]  MENÚ DE AJUSTES Y CONFIGURACIÓN PERSISTENTE

Se ha superado el requisito básico añadiendo una pantalla de Ajustes de la Aplicación (MainMenuSettings).

    Persistencia con SharedPreferences: El usuario puede definir manualmente el radio de detección (ejemplo. 500m ).

    Consumo Dinámico: El valor configurado se almacena de forma persistente y es consultado por la lógica de Geofencing antes de registrar cualquier nueva alarma, otorgando al usuario control total sobre la sensibilidad de la aplicación.

  ADAPTACIÓN DEL SERVICIO DE MENSAJERÍA (FCM)

Se ha realizado una refactorización profunda del FCMService. El servicio ahora procesa un payload de datos extendido. Cuando se recibe una instrucción de "alta" vía mensaje de datos, el servicio es capaz de parsear las nuevas claves lat y lon, integrando automáticamente la ubicación geográfica en la base de datos local sin intervención del usuario.

 DESAFÍOS TÉCNICOS Y RESOLUCIÓN DE PROBLEMAS

Optimización de Rendimiento (ANR)

Durante las pruebas en el emulador, se detectaron errores de tipo ANR (Application Not Responding) debido a la carga intensiva de Google Maps. Este problema se solventó mediante:

    La optimización de los recursos del emulador (asignación de 6GB de RAM).

    La implementación de tareas de carga de mapas de forma asíncrona, asegurando que el hilo principal permanezca liberado para la interacción del usuario.

 Seguridad de Permisos en Android Moderno

Se ha implementado la solicitud dinámica de permisos críticos:

    ACCESS_FINE_LOCATION para el mapa.

    ACCESS_BACKGROUND_LOCATION para asegurar la funcionalidad de las geocercas en Android 10 o superior, permitiendo que la app cumpla su función con la pantalla apagada.

CONCLUSIÓN

La Filmoteca ha evolucionado hacia una aplicación de servicios de plataforma completa. La combinación de Maps, Localización proactiva y Mensajería remota demuestra
una arquitectura robusta, escalable y centrada en el usuario, cumpliendo con todos los objetivos pedagógicos y técnicos de la asignatura.

Video mostrando la ejecucion de la App: https://mega.nz/file/qZllHYoJ#Lx6Dtgwgg6fUyKKDqyY5s-V_8HB9uAaYaW-EVe-2pAQ

# Sincronización de Plugins y Dependencias

Se configuró el entorno de compilación para asegurar la compatibilidad entre Firebase y Kotlin, utilizando las versiones:

    Gradle Plugin: 8.10.2
    JDK VERSION 17.0.12
    Kotlin: 1.9.0



/****************************************************************************************************/

# Práctica Tema 1 - Servicios de las Plataformas Móviles, SPM - Práctica Google Services



# 1. Objetivo de la Práctica

El objetivo principal de esta práctica ha sido la evolución de la aplicación Filmoteca mediante la integración de servicios en la nube de Google.
Se han implementado dos pilares fundamentales:

** Autenticación: Gestión de acceso mediante Google Sign-In, permitiendo identificar al usuario y personalizar la interfaz con su perfil. **

** Mensajería Push: Integración de Firebase Cloud Messaging (FCM) para permitir la actualización remota de la lista de películas (altas y bajas) mediante
mensajes de datos enviados desde un servidor.**

# 2. Implementación Técnica

   *A. Autenticación con Google*:  

   Se ha desarrollado un LoginActivity que actúa como puerta de enlace, la cual Utiliza GoogleSignInClient para gestionar el flujo de inicio de sesión.

   Se ha implementado la persistencia de sesión: si el usuario ya está identificado, la app redirige automáticamente a la lista principal.

   En la ventana "Acerca de...", se recupera la información del objeto GoogleSignInAccount para mostrar el nombre y correo del usuario activo.

*B. Firebase Cloud Messaging (FCM)*

   Se ha creado un servicio FCMService que extiende de FirebaseMessagingService.

    Procesamiento de Datos: El método onMessageReceived intercepta mensajes de datos con las claves operacion, titulo, director y anyo.

    Lógica de Negocio:

        Alta: Si la película no existe en FilmDataSource, se añade. Si existe, se actualizan sus campos.

        Baja: Si la película existe, se elimina de la lista local.

    Notificaciones Visuales: Implementación de NotificationManager con canales de notificación (NotificationChannel) para garantizar la compatibilidad con versiones modernas de Android.

#  3. Resolución de Problemas 

Durante el desarrollo, se solventaron varios obstáculos críticos:
Gestión de Permisos

    Internet: Se añadió <uses-permission android:name="android.permission.INTERNET" /> para permitir la comunicación con los servidores de Firebase.

    Notificaciones en Android 13+: Se detectó que las notificaciones no eran visibles por defecto en versiones recientes. Se solucionó añadiendo el permiso <uses-permission android:name="android.permission.POST_NOTIFICATIONS" /> y solicitándolo dinámicamente en el onCreate del LoginActivity.

# Configuración del Manifiesto

    Se registró correctamente el servicio de mensajería para que el sistema Android pueda despertar a la aplicación al recibir un mensaje, mediante el filtro:
    <action android:name="com.google.firebase.MESSAGING_EVENT" />.

# Sincronización de Plugins y Dependencias

Se configuró el entorno de compilación para asegurar la compatibilidad entre Firebase y Kotlin, utilizando las versiones:

    Gradle Plugin: 8.10.2
    JDK VERSION 17.0.12
    Kotlin: 1.9.0


    Google Services: 4.4.1 (necesario para procesar el archivo google-services.json).

# 4. Conclusión

La práctica demuestra con éxito cómo una aplicación local puede transformarse en una herramienta conectada. La integración de Google Sign-In mejora la seguridad y experiencia de usuario, mientras que FCM dota a la aplicación de dinamismo, permitiendo que la base de datos de la Filmoteca se mantenga actualizada en tiempo real sin intervención manual del usuario en el dispositivo.

El sistema de notificaciones visuales garantiza que el usuario esté siempre informado de los cambios realizados en su colección de películas.




## Actualización Práctica 3: Mapas y Localización

### Cambios realizados:
- **Modelo de datos:** Se han incorporado los campos `lat` (Double) y `lon` (Double) a la clase Film.
- **FCM:** El servicio de mensajería ahora procesa coordenadas geográficas en los mensajes de "alta".
- **Mapas:** Integración de Google Maps SDK. Se muestra un marcador con InfoWindow personalizado (Título, Director y Año).
- **Geofencing:** Implementación de avisos de proximidad en un radio de 500m mediante `GeofencingClient` y un `BroadcastReceiver`.
- **Permisos:** Gestión dinámica de permisos de ubicación (Fine y Background) para cumplimiento con normativas de Android 10+.
