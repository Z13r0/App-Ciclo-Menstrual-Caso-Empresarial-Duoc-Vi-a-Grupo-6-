package com.myciclo.app.clima

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

// api falsa para probar el repositorio sin salir a internet
private class ApiFalsa(
    private val respuesta: ClimaRespuesta? = null,
    private val falla: Boolean = false
) : ClimaApi {
    override suspend fun obtenerClima(
        latitud: Double,
        longitud: Double,
        campos: String,
        zona: String
    ): ClimaRespuesta {
        if (falla) throw RuntimeException("sin internet")
        return respuesta!!
    }
}

class ClimaRepositoryTest {

    @Test
    fun `devuelve temperatura y humedad cuando la api responde bien`() = runBlocking {
        val api = ApiFalsa(ClimaRespuesta(ClimaActual(17.5, 89)))
        val r = ClimaRepository(api).obtenerActual()
        assertEquals("17.5", r.temperatura)
        assertEquals("89", r.humedad)
    }

    // esta es la importante: si la api se cae la app igual tiene que poder
    // guardar la observacion del dia
    @Test
    fun `devuelve vacio y no lanza excepcion si la api falla`() = runBlocking {
        val r = ClimaRepository(ApiFalsa(falla = true)).obtenerActual()
        assertEquals(SIN_CLIMA, r)
    }

    @Test
    fun `devuelve vacio si la respuesta viene sin datos`() = runBlocking {
        val r = ClimaRepository(ApiFalsa(ClimaRespuesta(null))).obtenerActual()
        assertEquals(SIN_CLIMA, r)
    }

    @Test
    fun `devuelve vacio si falta alguno de los dos valores`() = runBlocking {
        val r = ClimaRepository(ApiFalsa(ClimaRespuesta(ClimaActual(17.5, null)))).obtenerActual()
        assertEquals(SIN_CLIMA, r)
    }

    @Test
    fun `la temperatura siempre usa punto decimal`() {
        assertEquals("17.5", ClimaRepository.formatearTemp(17.5))
        assertEquals("8.0", ClimaRepository.formatearTemp(8.0))
        assertEquals("-1.3", ClimaRepository.formatearTemp(-1.25))
    }

    @Test
    fun `arma el texto que se muestra en el detalle del dia`() {
        assertEquals("17.5 °C  ·  89 % de humedad", ClimaRepository.describir("17.5", "89"))
        assertEquals("17.5 °C", ClimaRepository.describir("17.5", ""))
        assertEquals("89 % de humedad", ClimaRepository.describir("", "89"))
    }

    // los registros viejos no tienen clima: el detalle no debe mostrar nada
    @Test
    fun `no muestra nada si el registro no trae clima`() {
        assertEquals("", ClimaRepository.describir("", ""))
    }
}
