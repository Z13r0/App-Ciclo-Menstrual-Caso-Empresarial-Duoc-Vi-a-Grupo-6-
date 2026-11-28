package com.myciclo.app.calendario

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.myciclo.app.data.AppDatabase
import com.myciclo.app.registro.Nivel
import com.myciclo.app.registro.RegistroEntity
import com.myciclo.app.registro.RegistroRepository
import com.myciclo.app.util.FechaUtils
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CalendarioViewModelTest {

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
    fun estado_actualizaDiaCicloCuandoSeGuardaRegistroEnRoom() = runBlocking {
        val userId = "test-user"
        val vm = CalendarioViewModel(app, userId)
        val repo = RegistroRepository(AppDatabase.obtener(app).registroDao(), userId)

        val hoy = FechaUtils.aFormatoIso(LocalDate.now())
        repo.guardar(
            RegistroEntity(
                userId = userId,
                fecha = hoy,
                inicioPeriodo = hoy,
                nivel = Nivel.ALTO.name,
                notas = "Prueba",
                foto = ""
            )
        )

        var intentos = 0
        while (vm.estado.value.diaCiclo == null && intentos < 100) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(25)
            intentos++
        }

        assertNotNull("El estado del calendario debe actualizarse tras guardar en Room", vm.estado.value.diaCiclo)
        assertEquals(1, vm.estado.value.diaCiclo)
        assertEquals(1, vm.estado.value.dias.size)
    }
}
