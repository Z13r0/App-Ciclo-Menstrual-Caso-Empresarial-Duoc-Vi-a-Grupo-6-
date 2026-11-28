package com.myciclo.app.calendario

import com.myciclo.app.registro.Nivel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CicloAnalisisTest {

    @Test
    fun cicloRegularProduceEstadoRegularYSinAlertas() {
        val inicios = listOf(
            LocalDate.of(2026, 7, 1),
            LocalDate.of(2026, 7, 29),
            LocalDate.of(2026, 8, 26),
            LocalDate.of(2026, 9, 23)
        )
        val stats = CicloAnalisis.calcularEstadisticasCiclo(inicios)
        assertNotNull(stats)
        assertEquals(28, stats!!.promedio)
        assertEquals(0, stats.variacion)
        assertEquals(EstadoRegularidad.REGULAR, CicloAnalisis.calcularRegularidad(stats, diaActual = 14))

        val alertas = CicloAnalisis.detectarAnomalias(
            estadisticas = stats,
            diaActual = 14,
            diasObservados = emptyList(),
            inicioCiclo = inicios.last()
        )
        assertTrue(alertas.isEmpty())
    }

    @Test
    fun cicloCortoMenorA21DiasGeneraAlertaEIrregularidad() {
        val inicios = listOf(
            LocalDate.of(2026, 8, 1),
            LocalDate.of(2026, 8, 19), // 18 días
            LocalDate.of(2026, 9, 16)  // 28 días
        )
        val stats = CicloAnalisis.calcularEstadisticasCiclo(inicios)!!
        assertEquals(EstadoRegularidad.IRREGULAR, CicloAnalisis.calcularRegularidad(stats, diaActual = 10))

        val alertas = CicloAnalisis.detectarAnomalias(
            estadisticas = stats,
            diaActual = 10,
            diasObservados = emptyList(),
            inicioCiclo = inicios.last()
        )
        assertTrue(alertas.any { it.titulo.contains("< 21 días") })
    }

    @Test
    fun cicloProlongadoYVariacionElevadaGeneranAlertas() {
        val inicios = listOf(
            LocalDate.of(2026, 6, 1),
            LocalDate.of(2026, 6, 25), // 24 días
            LocalDate.of(2026, 8, 7)   // 43 días
        )
        val stats = CicloAnalisis.calcularEstadisticasCiclo(inicios)!!
        assertEquals(EstadoRegularidad.IRREGULAR, CicloAnalisis.calcularRegularidad(stats, diaActual = 15))

        val alertas = CicloAnalisis.detectarAnomalias(
            estadisticas = stats,
            diaActual = 15,
            diasObservados = emptyList(),
            inicioCiclo = inicios.last()
        )
        assertTrue(alertas.any { it.titulo.contains("> 35 días") })
        assertTrue(alertas.any { it.titulo.contains("Variación elevada") })
    }

    @Test
    fun ausenciaDeHelechoTras18DiasGeneraAvisoInformativo() {
        val inicio = LocalDate.of(2026, 10, 1)
        val observaciones = (1L..12L).map {
            DiaObservado(inicio.plusDays(it), Nivel.NULO)
        }
        val alertas = CicloAnalisis.detectarAnomalias(
            estadisticas = null,
            diaActual = 19,
            diasObservados = observaciones,
            inicioCiclo = inicio
        )
        assertTrue(alertas.any {
            it.severidad == SeveridadAlerta.INFO && it.titulo.contains("Sin patrón de helecho")
        })
    }

    @Test
    fun menosDeDosIniciosDevuelveNullEnEstadisticas() {
        assertNull(CicloAnalisis.calcularEstadisticasCiclo(listOf(LocalDate.of(2026, 10, 1))))
    }

    @Test
    fun resumenClinicoIncluyeDatosYDescargo() {
        val estado = CalendarioEstado(
            inicioCicloActual = LocalDate.of(2026, 10, 1),
            diaCiclo = 12,
            fase = Fase.FOLICULAR,
            promedioCiclo = 28,
            variacionCiclo = 2,
            historialCiclos = listOf(27, 29, 28),
            regularidad = EstadoRegularidad.REGULAR
        )
        val texto = CicloAnalisis.construirResumenClinico(estado)
        assertTrue(texto.contains("Ciclo promedio: 28 días"))
        assertTrue(texto.contains("Ciclo regular"))
        assertTrue(texto.contains("autoconocimiento"))
    }
}
