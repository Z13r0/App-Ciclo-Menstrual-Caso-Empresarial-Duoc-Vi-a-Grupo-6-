package com.myciclo.app.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Reprograma el recordatorio diario EVA tras reiniciar el dispositivo.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            NotificacionHelper.crearCanal(context)
            NotificacionHelper.sincronizarNotificacion(context)
        }
    }
}
