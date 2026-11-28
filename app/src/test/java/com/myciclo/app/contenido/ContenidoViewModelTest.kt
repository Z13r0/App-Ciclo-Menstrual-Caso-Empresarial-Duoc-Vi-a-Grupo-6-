package com.myciclo.app.contenido

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContenidoViewModelTest {

    private lateinit var app: Application

    private class FakeFailingRemote : ContenidoRepository {
        override suspend fun obtenerGuias(): List<Guia> {
            throw RuntimeException("Sin conexión simulada")
        }
    }

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("guias_favoritas_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun cargaGuiasLocalesCuandoFallaApi_yFiltraFavoritasYBusqueda() = runBlocking {
        val vm = ContenidoViewModel(
            app = app,
            api = FakeFailingRemote(),
            local = ContenidoLocalRepository()
        )
        val collector = launch { vm.estado.collect {} }
        delay(20)

        var intentos = 0
        while (vm.estado.value !is ContenidoEstado.Listo && intentos < 100) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(20)
            intentos++
        }

        val listo = vm.estado.value as ContenidoEstado.Listo
        assertTrue(listo.sinConexion)
        assertEquals(7, listo.guias.size)

        vm.toggleFavorita(3)
        vm.toggleSoloFavoritas()
        intentos = 0
        while ((vm.estado.value as? ContenidoEstado.Listo)?.guias?.size != 1 && intentos < 50) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(20)
            intentos++
        }
        val favs = (vm.estado.value as ContenidoEstado.Listo).guias
        assertEquals(1, favs.size)
        assertEquals(3, favs.first().id)

        vm.toggleSoloFavoritas()
        vm.actualizarBusqueda("helecho")
        intentos = 0
        while ((vm.estado.value as? ContenidoEstado.Listo)?.guias?.none { it.id == 2 } != false && intentos < 50) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            delay(20)
            intentos++
        }
        val buscadas = (vm.estado.value as ContenidoEstado.Listo).guias
        assertTrue(buscadas.any { it.id == 2 })

        collector.cancel()
    }
}
