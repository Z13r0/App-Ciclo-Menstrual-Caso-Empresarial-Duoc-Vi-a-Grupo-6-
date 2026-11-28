package com.myciclo.app.calendario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.myciclo.app.data.AppDatabase
import com.myciclo.app.registro.Nivel
import com.myciclo.app.registro.RegistroEntity
import com.myciclo.app.registro.RegistroRepository
import com.myciclo.app.util.FechaUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class CalendarioEstado(
    val dias: Map<LocalDate, Nivel> = emptyMap(),
    val detalles: Map<LocalDate, RegistroEntity> = emptyMap(),
    val diasMenstruacion: Set<LocalDate> = emptySet(),
    val inicioCicloActual: LocalDate? = null,
    val ventana: Ventana? = null,
    val diaCiclo: Int? = null,
    val fase: Fase? = null,
    val promedioCiclo: Int? = null,
    val variacionCiclo: Int? = null,
    val historialCiclos: List<Int> = emptyList(),
    val regularidad: EstadoRegularidad = EstadoRegularidad.SIN_DATOS,
    val alertas: List<AlertaCiclo> = emptyList()
)

class CalendarioViewModel @JvmOverloads constructor(
    app: Application,
    userId: String = ""
) : AndroidViewModel(app) {

    private val repository = RegistroRepository(
        AppDatabase.obtener(app).registroDao(),
        userId
    )

    val estado: StateFlow<CalendarioEstado> = repository.registros
        .map { lista ->
            if (lista.isEmpty()) {
                CalendarioEstado()
            } else {
                val dias = lista.mapNotNull {
                    val fechaParsed = FechaUtils.parsear(it.fecha) ?: return@mapNotNull null
                    val nivelParsed = try {
                        Nivel.valueOf(it.nivel)
                    } catch (_: Exception) {
                        Nivel.NULO
                    }
                    DiaObservado(fechaParsed, nivelParsed)
                }

                val iniciosOrdenados = lista
                    .map { it.inicioPeriodo }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .mapNotNull { FechaUtils.parsear(it) }
                    .sorted()

                val inicioCiclo = iniciosOrdenados.lastOrNull()
                    ?: lista.firstNotNullOfOrNull { FechaUtils.parsear(it.inicioPeriodo) }
                    ?: LocalDate.now()

                val diasMenstruacion = iniciosOrdenados.flatMap { inicio ->
                    (0L..4L).map { offset -> inicio.plusDays(offset) }
                }.toSet()

                val hoy = LocalDate.now()
                val ventana = calcularVentana(dias, inicioCiclo)
                val dia = diaDelCiclo(inicioCiclo, hoy).coerceAtLeast(1)
                val estadisticas = CicloAnalisis.calcularEstadisticasCiclo(iniciosOrdenados)
                val regularidad = CicloAnalisis.calcularRegularidad(estadisticas, dia)
                val alertas = CicloAnalisis.detectarAnomalias(
                    estadisticas = estadisticas,
                    diaActual = dia,
                    diasObservados = dias,
                    inicioCiclo = inicioCiclo
                )

                CalendarioEstado(
                    dias = dias.associateBy({ it.fecha }, { it.nivel }),
                    detalles = lista.mapNotNull { reg ->
                        FechaUtils.parsear(reg.fecha)?.let { it to reg }
                    }.toMap(),
                    diasMenstruacion = diasMenstruacion,
                    inicioCicloActual = inicioCiclo,
                    ventana = ventana,
                    diaCiclo = dia,
                    fase = faseDelCiclo(dia, ventana, hoy),
                    promedioCiclo = estadisticas?.promedio,
                    variacionCiclo = estadisticas?.variacion,
                    historialCiclos = estadisticas?.duraciones ?: emptyList(),
                    regularidad = regularidad,
                    alertas = alertas
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, CalendarioEstado())
}
