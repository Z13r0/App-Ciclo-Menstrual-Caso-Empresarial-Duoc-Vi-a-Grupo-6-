package com.myciclo.app.registro

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.myciclo.app.data.AppDatabase
import com.myciclo.app.util.FechaUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RegistroViewModelTest {

    private lateinit var app: Application

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        AppDatabase.reiniciarParaPruebas()
        app.deleteDatabase("myciclo.db")
    }

    @After
    fun teardown() {
        AppDatabase.reiniciarParaPruebas()
    }

    @Test
    fun guardar_rechazaFechaFutura() {
        val vm = RegistroViewModel(app, "test-user")
        val manana = FechaUtils.aFormatoIso(LocalDate.now().plusDays(1))
        val hoy = FechaUtils.hoyIso()

        vm.guardar(manana, hoy, Nivel.ALTO, "Nota", "")
        assertTrue(vm.mensaje.value.contains("futura", ignoreCase = true))
    }

    @Test
    fun guardar_rechazaInicioPeriodoPosteriorARegistro() {
        val vm = RegistroViewModel(app, "test-user")
        val ayer = FechaUtils.aFormatoIso(LocalDate.now().minusDays(1))
        val hoy = FechaUtils.hoyIso()

        vm.guardar(ayer, hoy, Nivel.MEDIO, "Nota", "")
        assertTrue(vm.mensaje.value.contains("posterior", ignoreCase = true))
    }

    @Test
    fun guardar_rechazaNotasMayoresA1000Caracteres() {
        val vm = RegistroViewModel(app, "test-user")
        val hoy = FechaUtils.hoyIso()
        val notaLarga = "a".repeat(1001)

        vm.guardar(hoy, hoy, Nivel.NULO, notaLarga, "")
        assertTrue(vm.mensaje.value.contains("1000"))
    }

    @Test
    fun guardar_filtraPorTextoYNivelEnBitacora() = runBlocking {
        val vm = RegistroViewModel(app, "test-user")
        val collector = launch { vm.registros.collect {} }
        delay(20)

        val hoy = LocalDate.now()
        val hoyIso = FechaUtils.aFormatoIso(hoy)
        val ayerIso = FechaUtils.aFormatoIso(hoy.minusDays(1))

        vm.guardar(hoyIso, ayerIso, Nivel.ALTO, "Helecho cristalino", "")
        vm.guardar(ayerIso, ayerIso, Nivel.NULO, "Sin patron visible", "")

        var intentos = 0
        while (vm.registros.value.size < 2 && intentos < 100) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(25)
            intentos++
        }
        assertEquals(2, vm.registros.value.size)

        vm.actualizarBusqueda("cristalino")
        intentos = 0
        while (vm.registros.value.size != 1 && intentos < 50) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(20)
            intentos++
        }
        assertEquals(1, vm.registros.value.size)
        assertEquals(Nivel.ALTO.name, vm.registros.value.first().nivel)

        vm.actualizarBusqueda("")
        vm.actualizarFiltroNivel(Nivel.NULO)
        intentos = 0
        while ((vm.registros.value.size != 1 || vm.registros.value.first().nivel != Nivel.NULO.name) && intentos < 50) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(20)
            intentos++
        }
        assertEquals(Nivel.NULO.name, vm.registros.value.first().nivel)

        collector.cancel()
    }
}
