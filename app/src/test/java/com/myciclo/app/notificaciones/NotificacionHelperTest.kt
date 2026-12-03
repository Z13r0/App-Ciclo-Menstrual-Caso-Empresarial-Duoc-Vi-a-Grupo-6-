package com.myciclo.app.notificaciones

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NotificacionHelperTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("myciclo_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun bootReceiver_reprogramaAlarmaCuandoNotificacionesEstanActivas() {
        val prefs = AjustesPreferences(context)
        prefs.notificacionesActivadas = true
        prefs.horaRecordatorio = 21
        prefs.minutoRecordatorio = 15

        BootReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarm = Shadows.shadowOf(alarmManager)
        assertNotNull(shadowAlarm.scheduledAlarms.lastOrNull())
    }

    @Test
    fun cancelarRecordatorio_eliminaAlarmaProgramada() {
        NotificacionHelper.programarRecordatorioDiario(context, 9, 0)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarm = Shadows.shadowOf(alarmManager)
        assertNotNull(shadowAlarm.scheduledAlarms.lastOrNull())

        NotificacionHelper.cancelarRecordatorio(context)
        assertEquals(0, shadowAlarm.scheduledAlarms.size)
    }

    @Test
    fun programarRecordatorio_acotaHoraYMinutoFueraDeRango() {
        NotificacionHelper.programarRecordatorioDiario(context, 99, -5)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val scheduled = Shadows.shadowOf(alarmManager).scheduledAlarms.lastOrNull()
        assertNotNull(scheduled)
        assertEquals(AlarmManager.INTERVAL_DAY, scheduled!!.intervalMs)
    }
}
