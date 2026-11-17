package com.mirutina.calistenia.wear.temporizador

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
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
 * Servicio en primer plano que existe SOLO mientras un descanso corre o su alarma suena:
 *  - Ongoing Activity: el descanso aparece en la esfera y al tocarlo se vuelve al temporizador.
 *  - Wakelock parcial con tiempo máximo: el aviso llega a la hora aunque la pantalla esté apagada.
 *  - Al terminar: vibración fuerte que se repite (y sonido, si está activado) hasta que se toque
 *    un botón del temporizador o "Detener" en el aviso. Por seguridad se apaga sola a los 2 min.
 * Al pausar, reiniciar o detener la alarma se detiene (Cronometro llama a stopService).
 */
class ServicioTemporizador : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private val alTerminar = Runnable { terminar() }
    private val apagarAlarmaSola = Runnable { Cronometro.detenerAlarma(this) }
    private var alarmaSonando = false
    private var tono: Ringtone? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACCION_DETENER) {
            Cronometro.detenerAlarma(this) // cambia el estado y detiene este servicio
            stopSelf()
            return START_NOT_STICKY
        }
        pararAlarma() // un descanso nuevo apaga la alarma del anterior
        val e = Cronometro.estado.value
        if (e.fase != Cronometro.Fase.CORRIENDO) {
            stopSelf()
            return START_NOT_STICKY
        }
        crearCanales(this)
        val restante = e.restanteAhora()

        ServiceCompat.startForeground(this, ID_EN_CURSO, notificacionEnCurso(e, restante), TIPO_FGS)
        tomarWakeLock(restante + 10_000L) // se suelta solo aunque algo falle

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
        Cronometro.marcarTerminado(this)
        alarmaSonando = true
        // Primero la vibración que se repite: así la vibración propia del aviso no la reemplaza.
        vibrarSinParar(this)
        if (e.sonido) sonarSinParar()
        encenderPantalla()

        // El servicio sigue en primer plano mientras suena, ahora con el aviso "¡A la serie!".
        // Con la app a la vista, un aviso discreto (la pantalla ya muestra el temporizador).
        val aviso = if (Cronometro.appVisible) avisoFin(e.nombre, CANAL_EN_CURSO) else avisoFin(e.nombre, CANAL_FIN)
        ServiceCompat.startForeground(this, ID_FIN, aviso, TIPO_FGS)
        NotificationManagerCompat.from(this).cancel(ID_EN_CURSO)

        tomarWakeLock(SEGURIDAD_MS + 5_000L)
        handler.postDelayed(apagarAlarmaSola, SEGURIDAD_MS)
    }

    /** "¡A la serie!" con el botón Detener. Tocarlo abre el temporizador. */
    private fun avisoFin(nombre: String, canal: String) = NotificationCompat.Builder(this, canal)
        .setSmallIcon(R.drawable.ic_temporizador)
        .setContentTitle("¡A la serie!")
        .setContentText(nombre)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setOngoing(true)
        .setContentIntent(intentAbrir(this))
        // Enciende la pantalla con el temporizador aunque el reloj esté en reposo.
        .setFullScreenIntent(intentAbrir(this), true)
        .addAction(
            R.drawable.ic_temporizador, "Detener",
            PendingIntent.getService(
                this, 2, Intent(this, ServicioTemporizador::class.java).setAction(ACCION_DETENER),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
        .build()

    private fun tomarWakeLock(ms: Long) {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = (getSystemService(POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MiRutina:descanso")
            .apply { acquire(ms) }
    }

    /** Enciende la pantalla unos segundos para ver el temporizador sin tocar el reloj. */
    @Suppress("DEPRECATION")
    private fun encenderPantalla() {
        try {
            (getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "MiRutina:finDescanso",
            ).acquire(3_000L)
        } catch (_: Exception) { }
    }

    /** Sonido de alarma del reloj en bucle; si no tiene, un pitido. */
    private fun sonarSinParar() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val r = uri?.let { RingtoneManager.getRingtone(this, it) }
            if (r != null) {
                r.audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
                if (Build.VERSION.SDK_INT >= 28) r.isLooping = true
                r.play()
                tono = r
            } else {
                val t = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                t.startTone(ToneGenerator.TONE_PROP_BEEP2, 800)
                handler.postDelayed({ t.release() }, 1_200L)
            }
        } catch (_: Exception) { }
    }

    private fun pararAlarma() {
        handler.removeCallbacks(apagarAlarmaSola)
        if (alarmaSonando) {
            vibrador(this).cancel()
            alarmaSonando = false
        }
        tono?.let { runCatching { it.stop() } }
        tono = null
        NotificationManagerCompat.from(this).cancel(ID_FIN)
    }

    override fun onDestroy() {
        handler.removeCallbacks(alTerminar)
        pararAlarma()
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }

    companion object {
        private const val CANAL_EN_CURSO = "descanso_en_curso"
        private const val CANAL_FIN = "descanso_fin_vibra"
        /** Tres pulsos, el último largo: se nota con el reloj en la muñeca entrenando. */
        private val PATRON = longArrayOf(0, 600, 250, 600, 250, 1000)
        /** El mismo, con una pausa al final para repetirlo hasta que se toque un botón. */
        private val PATRON_ALARMA = longArrayOf(0, 600, 250, 600, 250, 1000, 700)
        private const val ID_EN_CURSO = 2001
        private const val ID_FIN = 2002
        private const val SEGURIDAD_MS = 120_000L
        private const val ACCION_DETENER = "com.mirutina.calistenia.DETENER_ALARMA"
        private val TIPO_FGS = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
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
                        setSound(null, null) // el sonido es opcional y lo pone sonarSinParar()
                    }
            )
            nm.deleteNotificationChannel("descanso_fin") // canal de una versión de prueba
        }

        private fun intentAbrir(ctx: Context): PendingIntent = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java)
                .putExtra(EXTRA_ABRIR_TEMPORIZADOR, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        private fun vibrador(ctx: Context) =
            (ctx.getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator

        /** Vibración fuerte que se repite hasta que se cancele (pararAlarma). */
        fun vibrarSinParar(ctx: Context) {
            val efecto = VibrationEffect.createWaveform(
                PATRON_ALARMA,
                intArrayOf(0, 255, 0, 255, 0, 255, 0),
                0, // repetir desde el inicio
            )
            if (Build.VERSION.SDK_INT >= 33) {
                vibrador(ctx).vibrate(efecto, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
            } else {
                @Suppress("DEPRECATION")
                vibrador(ctx).vibrate(efecto)
            }
        }
    }
}
