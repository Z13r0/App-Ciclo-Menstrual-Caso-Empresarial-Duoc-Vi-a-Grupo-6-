package com.myciclo.app.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.myciclo.app.MainActivity
import com.myciclo.app.R

/**
 * Recibe la alarma programada y muestra la notificación diaria con el ícono oficial de myCiclo.
 */
class RecordatorioReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val openApp = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = android.app.PendingIntent.getActivity(
            context,
            0,
            openApp,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, NotificacionHelper.CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacion_myciclo)
            .setColor(ContextCompat.getColor(context, R.color.ic_launcher_background))
            .setContentTitle("Recordatorio myCiclo")
            .setContentText("¿Ya observaste el patrón en EVA hoy? Regístralo en tu bitácora.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "¿Ya observaste el patrón en EVA hoy? Regístralo en tu bitácora. " +
                            "EVA es una herramienta de autoconocimiento, no un método anticonceptivo."
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(NotificacionHelper.NOTIF_ID, notificacion)
        } catch (_: SecurityException) {
            // Permiso no concedido; se ignora para evitar cierres inesperados
        }
    }
}
