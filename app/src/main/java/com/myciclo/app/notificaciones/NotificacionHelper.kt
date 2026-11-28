package com.myciclo.app.notificaciones

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Gestiona el canal de notificaciones y programa el recordatorio diario
 * para observar EVA.
 */
object NotificacionHelper {

    const val CANAL_ID = "eva_recordatorio"
    const val NOTIF_ID = 1001

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Recordatorio EVA",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Recordatorio diario para observar el patrón en EVA"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(canal)
        }
    }

    fun sincronizarNotificacion(context: Context) {
        val prefs = AjustesPreferences(context)
        if (prefs.notificacionesActivadas) {
            programarRecordatorioDiario(context, prefs.horaRecordatorio, prefs.minutoRecordatorio)
        } else {
            cancelarRecordatorio(context)
        }
    }

    fun programarRecordatorioDiario(
        context: Context,
        hora: Int = 9,
        minuto: Int = 0
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RecordatorioReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val horaSegura = hora.coerceIn(0, 23)
        val minutoSeguro = minuto.coerceIn(0, 59)

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, horaSegura)
            set(Calendar.MINUTE, minutoSeguro)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    fun cancelarRecordatorio(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RecordatorioReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
    }
}
