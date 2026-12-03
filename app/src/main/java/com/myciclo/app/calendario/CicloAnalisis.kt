package com.myciclo.app.calendario

import com.myciclo.app.registro.Nivel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SeveridadAlerta { INFO, ATENCION }

enum class EstadoRegularidad(val etiqueta: String) {
    REGULAR("Ciclo regular"),
    MODERADA("Variación moderada"),
    IRREGULAR("Irregularidad detectada"),
    SIN_DATOS("En observación")
}

data class AlertaCiclo(
    val titulo: String,
    val descripcion: String,
    val severidad: SeveridadAlerta,
    val guiaIdSugerida: Int? = null
)

data class EstadisticasCiclo(
    val promedio: Int,
    val variacion: Int,
    val duraciones: List<Int>
)

object CicloAnalisis {

    fun calcularEstadisticasCiclo(iniciosOrdenados: List<LocalDate>): EstadisticasCiclo? {
        if (iniciosOrdenados.size < 2) return null

        val duraciones = iniciosOrdenados.zipWithNext { anterior, siguiente ->
            ChronoUnit.DAYS.between(anterior, siguiente).toInt()
        }.filter { it >= 10 }

        if (duraciones.isEmpty()) return null

        val promedio = duraciones.average().roundToInt()
        val variacion = duraciones.maxOf { abs(it - promedio) }

        return EstadisticasCiclo(promedio, variacion, duraciones)
    }

    fun calcularRegularidad(
        estadisticas: EstadisticasCiclo?,
        diaActual: Int
    ): EstadoRegularidad {
        if (estadisticas == null) {
            return if (diaActual > 38) EstadoRegularidad.IRREGULAR else EstadoRegularidad.SIN_DATOS
        }
        val tieneAnomaliaRango = estadisticas.duraciones.any { it < 21 || it > 35 }
        return when {
            tieneAnomaliaRango || estadisticas.variacion > 7 || diaActual > estadisticas.promedio + 7 ->
                EstadoRegularidad.IRREGULAR
            estadisticas.variacion in 4..7 ->
                EstadoRegularidad.MODERADA
            else ->
                EstadoRegularidad.REGULAR
        }
    }

    fun detectarAnomalias(
        estadisticas: EstadisticasCiclo?,
        diaActual: Int,
        diasObservados: List<DiaObservado>,
        inicioCiclo: LocalDate
    ): List<AlertaCiclo> {
        val alertas = mutableListOf<AlertaCiclo>()

        if (estadisticas != null) {
            val ciclosCortos = estadisticas.duraciones.count { it < 21 }
            if (ciclosCortos > 0) {
                alertas += AlertaCiclo(
                    titulo = "Ciclo más corto de lo habitual (< 21 días)",
                    descripcion = "Se detectó al menos un ciclo menor a 21 días. Observa tus próximos registros y consulta con un profesional si se repite.",
                    severidad = SeveridadAlerta.ATENCION,
                    guiaIdSugerida = 2
                )
            }

            val ciclosLargos = estadisticas.duraciones.count { it > 35 }
            if (ciclosLargos > 0) {
                alertas += AlertaCiclo(
                    titulo = "Ciclo prolongado (> 35 días)",
                    descripcion = "Se registró un intervalo mayor a 35 días entre períodos. El estrés, cambios de rutina u otros factores pueden influir.",
                    severidad = SeveridadAlerta.ATENCION,
                    guiaIdSugerida = 5
                )
            }

            if (estadisticas.variacion > 7) {
                alertas += AlertaCiclo(
                    titulo = "Variación elevada entre ciclos (±${estadisticas.variacion} días)",
                    descripcion = "La duración entre tus ciclos varía más de 7 días respecto a tu promedio de ${estadisticas.promedio} días.",
                    severidad = SeveridadAlerta.ATENCION,
                    guiaIdSugerida = 4
                )
            }
        }

        val limiteEsperado = (estadisticas?.promedio ?: 35) + 7
        if (diaActual > limiteEsperado) {
            alertas += AlertaCiclo(
                titulo = "Ciclo en curso extendido (Día $diaActual)",
                descripcion = "Han pasado $diaActual días desde el último inicio de período registrado. Si ya inició un nuevo período, actualiza la fecha.",
                severidad = SeveridadAlerta.ATENCION,
                guiaIdSugerida = 3
            )
        }

        val observacionesCicloActual = diasObservados
            .filter { !it.fecha.isBefore(inicioCiclo) }
            .sortedBy { it.fecha }

        if (observacionesCicloActual.size >= 10 &&
            observacionesCicloActual.none { it.nivel != Nivel.NULO } &&
            diaActual >= 18
        ) {
            alertas += AlertaCiclo(
                titulo = "Sin patrón de helecho en este ciclo",
                descripcion = "Aún no se observa cristalización tipo helecho. Recuerda dejar secar la muestra completa antes de observar en EVA.",
                severidad = SeveridadAlerta.INFO,
                guiaIdSugerida = 1
            )
        }

        return alertas
    }

    fun construirResumenClinico(estado: CalendarioEstado): String {
        val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val sb = StringBuilder()
        sb.appendLine("Resumen de Bitácora myCiclo (EVA)")
        sb.appendLine("--------------------------------")
        estado.inicioCicloActual?.let {
            sb.appendLine("Último inicio de período: ${it.format(fmt)}")
        }
        estado.diaCiclo?.let {
            sb.appendLine("Día actual del ciclo: Día $it (${estado.fase?.texto ?: "-"})")
        }
        sb.appendLine("Estado de regularidad: ${estado.regularidad.etiqueta}")
        if (estado.promedioCiclo != null && estado.variacionCiclo != null) {
            sb.appendLine("Ciclo promedio: ${estado.promedioCiclo} días (±${estado.variacionCiclo} días)")
        }
        if (estado.historialCiclos.isNotEmpty()) {
            sb.appendLine("Historial reciente de ciclos: ${estado.historialCiclos.joinToString(", ") { "$it días" }}")
        }
        estado.ventana?.let {
            sb.appendLine("Ventana EVA reciente: ${it.inicio.format(fmt)} al ${it.fin.format(fmt)}")
        }
        sb.appendLine("Total de observaciones registradas: ${estado.dias.size}")
        if (estado.alertas.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Alertas informativas detectadas:")
            estado.alertas.forEach { sb.appendLine("- ${it.titulo}") }
        }
        sb.appendLine()
        sb.appendLine("Nota: EVA es una herramienta de autoconocimiento y educación; no sustituye evaluación médica.")
        return sb.toString()
    }
}
