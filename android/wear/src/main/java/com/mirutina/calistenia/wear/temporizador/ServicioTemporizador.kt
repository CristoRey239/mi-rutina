package com.mirutina.calistenia.wear.temporizador

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status
import com.mirutina.calistenia.wear.MainActivity
import com.mirutina.calistenia.wear.R

/**
 * Servicio en primer plano que existe SOLO mientras un descanso está corriendo:
 *  - Ongoing Activity: el descanso aparece en la esfera y al tocarlo se vuelve al temporizador.
 *  - Wakelock parcial con tiempo máximo: el aviso llega a la hora aunque la pantalla esté apagada.
 *  - Al terminar: vibración fuerte, sonido opcional y aviso; luego se detiene y suelta todo.
 * Al pausar o reiniciar se detiene (Cronometro llama a stopService), así no gasta batería.
 */
class ServicioTemporizador : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private val alTerminar = Runnable { terminar() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val e = Cronometro.estado.value
        if (e.fase != Cronometro.Fase.CORRIENDO) {
            stopSelf()
            return START_NOT_STICKY
        }
        crearCanales(this)
        val restante = e.restanteAhora()

        ServiceCompat.startForeground(
            this, ID_EN_CURSO, notificacionEnCurso(e, restante),
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0,
        )

        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = (getSystemService(POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MiRutina:descanso")
            .apply { acquire(restante + 10_000L) } // se suelta solo aunque algo falle

        handler.removeCallbacks(alTerminar)
        handler.postDelayed(alTerminar, restante)
        // Si Android cierra el servicio, no lo revive: el temporizador ya no tendría sentido.
        return START_NOT_STICKY
    }

    private fun notificacionEnCurso(e: Cronometro.Estado, restante: Long): android.app.Notification {
        val abrir = intentAbrir(this)
        val builder = NotificationCompat.Builder(this, CANAL_EN_CURSO)
            .setSmallIcon(R.drawable.ic_temporizador)
            .setContentTitle(e.nombre)
            .setContentText("Descanso")
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(abrir)
            // Cuenta regresiva que dibuja el sistema: no hay que actualizar la notificación cada segundo.
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setWhen(System.currentTimeMillis() + restante)

        val estado = Status.Builder()
            .addTemplate("#tiempo# · ${e.nombre}")
            .addPart("tiempo", Status.TimerPart(e.finElapsed))
            .build()
        OngoingActivity.Builder(applicationContext, ID_EN_CURSO, builder)
            .setStaticIcon(R.drawable.ic_temporizador)
            .setTouchIntent(abrir)
            .setStatus(estado)
            .setTitle("Descanso")
            .build()
            .apply(applicationContext)
        return builder.build()
    }

    private fun terminar() {
        val e = Cronometro.estado.value
        Cronometro.marcarTerminado()
        // El aviso trae la vibración (así el reloj lo muestra encima o enciende la pantalla).
        // Si la app está a la vista o no hay permiso de avisos, se vibra directamente.
        if (!avisoFin(e.nombre)) vibrar(this)
        if (e.sonido) sonar()
        encenderPantalla()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /** Publica "¡A la serie!". Devuelve false si no se publicó. */
    private fun avisoFin(nombre: String): Boolean {
        if (Cronometro.appVisible || !NotificationManagerCompat.from(this).areNotificationsEnabled()) return false
        val n = NotificationCompat.Builder(this, CANAL_FIN)
            .setSmallIcon(R.drawable.ic_temporizador)
            .setContentTitle("¡A la serie!")
            .setContentText(nombre)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(PATRON)
            .setAutoCancel(true)
            .setTimeoutAfter(60_000L)
            .setContentIntent(intentAbrir(this))
            // Enciende la pantalla y muestra "¡A la serie!" aunque el reloj esté en reposo.
            .setFullScreenIntent(intentAbrir(this), true)
            .build()
        return try { NotificationManagerCompat.from(this).notify(ID_FIN, n); true } catch (_: SecurityException) { false }
    }

    /** Enciende la pantalla unos segundos para ver "¡A la serie!" sin tocar el reloj. */
    @Suppress("DEPRECATION")
    private fun encenderPantalla() {
        try {
            (getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "MiRutina:finDescanso",
            ).acquire(3_000L)
        } catch (_: Exception) { }
    }

    private fun sonar() {
        try {
            val tono = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            tono.startTone(ToneGenerator.TONE_PROP_BEEP2, 800)
            handler.postDelayed({ tono.release() }, 1_200L)
        } catch (_: Exception) { }
    }

    override fun onDestroy() {
        handler.removeCallbacks(alTerminar)
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }

    companion object {
        private const val CANAL_EN_CURSO = "descanso_en_curso"
        private const val CANAL_FIN = "descanso_fin_vibra"
        /** Tres pulsos, el último largo: se nota con el reloj en la muñeca entrenando. */
        private val PATRON = longArrayOf(0, 600, 250, 600, 250, 1000)
        private const val ID_EN_CURSO = 2001
        private const val ID_FIN = 2002
        const val EXTRA_ABRIR_TEMPORIZADOR = "abrir_temporizador"

        fun crearCanales(ctx: Context) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(CANAL_EN_CURSO, "Descanso en curso", NotificationManager.IMPORTANCE_LOW)
                    .apply { setShowBadge(false) }
            )
            nm.createNotificationChannel(
                NotificationChannel(CANAL_FIN, "Fin del descanso", NotificationManager.IMPORTANCE_HIGH)
                    .apply {
                        enableVibration(true)
                        vibrationPattern = PATRON
                        setSound(null, null) // el sonido es opcional y lo pone sonar()
                    }
            )
            nm.deleteNotificationChannel("descanso_fin") // canal de una versión de prueba
        }

        fun quitarAvisoFin(ctx: Context) = NotificationManagerCompat.from(ctx).cancel(ID_FIN)

        private fun intentAbrir(ctx: Context): PendingIntent = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java)
                .putExtra(EXTRA_ABRIR_TEMPORIZADOR, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        /** El mismo patrón a máxima fuerza, cuando no hay aviso. */
        fun vibrar(ctx: Context) {
            val vibrador = (ctx.getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            val efecto = VibrationEffect.createWaveform(
                PATRON,
                intArrayOf(0, 255, 0, 255, 0, 255),
                -1,
            )
            if (Build.VERSION.SDK_INT >= 33) {
                vibrador.vibrate(efecto, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            } else {
                @Suppress("DEPRECATION")
                vibrador.vibrate(efecto)
            }
        }
    }
}
