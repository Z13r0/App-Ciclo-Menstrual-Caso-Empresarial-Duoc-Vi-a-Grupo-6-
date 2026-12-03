package com.myciclo.app.calendario

import android.app.Application
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myciclo.app.clima.ClimaRepository
import com.myciclo.app.registro.Fotos
import com.myciclo.app.registro.Nivel
import com.myciclo.app.registro.RegistroEntity
import com.myciclo.app.registro.VisorFotoDialog
import com.myciclo.app.ui.componentes.AvisoEva
import com.myciclo.app.ui.theme.AlertaAmbar
import com.myciclo.app.ui.theme.AlertaAmbarContainer
import com.myciclo.app.ui.theme.EvaAltoColor
import com.myciclo.app.ui.theme.EvaMedioColor
import com.myciclo.app.ui.theme.EvaNuloColor
import com.myciclo.app.ui.theme.MenstruacionColor
import com.myciclo.app.ui.theme.OnAlertaAmbarContainer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val meses = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalendarioScreen(
    userId: String = "",
    onRegistrarDia: (LocalDate) -> Unit = {},
    onEditarRegistro: (RegistroEntity) -> Unit = {},
    onIrAGuias: () -> Unit = {},
    vm: CalendarioViewModel = run {
        val context = LocalContext.current
        viewModel(
            key = "CalendarioViewModel_$userId",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CalendarioViewModel(context.applicationContext as Application, userId) as T
                }
            }
        )
    }
) {
    val context = LocalContext.current
    val estado by vm.estado.collectAsState()
    var mes by remember { mutableStateOf(YearMonth.now()) }
    val hoy = remember { LocalDate.now() }
    val formatoCorto = remember { DateTimeFormatter.ofPattern("dd/MM") }
    val formatoLargo = remember { DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", Locale("es", "CL")) }

    var seleccionado by remember { mutableStateOf<LocalDate?>(null) }
    var mostrarDetalleAnomalias by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ---------- TARJETA RESUMEN DEL CICLO ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (estado.diaCiclo != null) {
                                        "Día ${estado.diaCiclo} del ciclo"
                                    } else {
                                        "Comienza tu bitácora"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.testTag("cycle_day_title")
                                )
                            }

                            // Chip de regularidad
                            val (regBg, regFg) = when (estado.regularidad) {
                                EstadoRegularidad.REGULAR -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                EstadoRegularidad.MODERADA -> AlertaAmbarContainer to OnAlertaAmbarContainer
                                EstadoRegularidad.IRREGULAR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                                EstadoRegularidad.SIN_DATOS -> MaterialTheme.colorScheme.surface.copy(alpha = 0.8f) to MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                color = regBg,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = estado.regularidad.etiqueta,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = regFg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Pills de Fase + Ventana EVA
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            estado.fase?.let { fase ->
                                val esVentana = fase == Fase.VENTANA
                                val esMenstruacion = fase == Fase.MENSTRUACION
                                Surface(
                                    color = when {
                                        esVentana -> MaterialTheme.colorScheme.tertiary
                                        esMenstruacion -> MenstruacionColor
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = fase.texto,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            estado.ventana?.let { ventana ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    shape = CircleShape
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "Ventana EVA: ${ventana.inicio.format(formatoCorto)} - ${ventana.fin.format(formatoCorto)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Estadísticas promedio
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            val promedio = estado.promedioCiclo
                            val variacion = estado.variacionCiclo
                            Text(
                                text = if (promedio != null && variacion != null) {
                                    "Ciclo promedio: $promedio días · Variación: ±$variacion días"
                                } else {
                                    "Registra al menos 2 inicios de período para calcular regularidad."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                            )
                        }

                        // Banner interactivo de anomalías
                        if (estado.alertas.isNotEmpty()) {
                            val alertaPrincipal = estado.alertas.first()
                            val esAtencion = alertaPrincipal.severidad == SeveridadAlerta.ATENCION
                            Surface(
                                onClick = { mostrarDetalleAnomalias = !mostrarDetalleAnomalias },
                                color = if (esAtencion) {
                                    AlertaAmbarContainer.copy(alpha = 0.92f)
                                } else {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cycle_anomaly_banner")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (esAtencion) Icons.Rounded.WarningAmber else Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = if (esAtencion) AlertaAmbar else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = alertaPrincipal.titulo,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (esAtencion) OnAlertaAmbarContainer else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (mostrarDetalleAnomalias) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = "Ver detalle de anomalías",
                                            tint = if (esAtencion) OnAlertaAmbarContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    AnimatedVisibility(visible = mostrarDetalleAnomalias) {
                                        Column(
                                            modifier = Modifier.padding(top = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            HorizontalDivider(
                                                color = (if (esAtencion) OnAlertaAmbarContainer else MaterialTheme.colorScheme.outline)
                                                    .copy(alpha = 0.18f)
                                            )
                                            estado.alertas.forEach { alerta ->
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        text = "• ${alerta.titulo}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = OnAlertaAmbarContainer
                                                    )
                                                    Text(
                                                        text = alerta.descripcion,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnAlertaAmbarContainer.copy(alpha = 0.9f)
                                                    )
                                                }
                                            }
                                            if (estado.historialCiclos.isNotEmpty()) {
                                                Text(
                                                    text = "Duración de ciclos registrados: ${estado.historialCiclos.joinToString(" · ") { "$it d" }}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = OnAlertaAmbarContainer
                                                )
                                            }
                                            TextButton(
                                                onClick = onIrAGuias,
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text("Consultar guías educativas sobre el ciclo")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (estado.diaCiclo != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    onClick = {
                                        val resumen = CicloAnalisis.construirResumenClinico(estado)
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Resumen de Bitácora myCiclo")
                                            putExtra(Intent.EXTRA_TEXT, resumen)
                                        }
                                        context.startActivity(
                                            Intent.createChooser(sendIntent, "Exportar resumen myCiclo")
                                        )
                                    },
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("export_cycle_summary_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Exportar resumen",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (estado.historialCiclos.isNotEmpty()) {
                GraficaDuracionCiclos(
                    duraciones = estado.historialCiclos.takeLast(6),
                    promedio = estado.promedioCiclo
                )
            }

            // ---------- CALENDARIO MENSUAL INTERACTIVO ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { mes = mes.minusMonths(1) },
                            modifier = Modifier.testTag("calendar_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Mes anterior"
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${meses[mes.monthValue - 1]} ${mes.year}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (mes != YearMonth.now()) {
                                Surface(
                                    onClick = { mes = YearMonth.now() },
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "Hoy",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { mes = mes.plusMonths(1) },
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Mes siguiente"
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Encabezado Días
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("L", "M", "M", "J", "V", "S", "D").forEach { diaSemana ->
                            Text(
                                text = diaSemana,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    AnimatedContent(targetState = mes, label = "monthGrid") { mesActual ->
                        val vacios = mesActual.atDay(1).dayOfWeek.value - 1
                        val celdas = List(vacios) { null } + (1..mesActual.lengthOfMonth()).map { mesActual.atDay(it) }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            celdas.chunked(7).forEach { semana ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    semana.forEach { dia ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (dia != null) {
                                                CeldaDia(
                                                    dia = dia,
                                                    esHoy = dia == hoy,
                                                    esMenstruacion = estado.diasMenstruacion.contains(dia),
                                                    nivel = estado.dias[dia],
                                                    enVentana = estado.ventana?.contiene(dia) == true,
                                                    onClick = { seleccionado = dia }
                                                )
                                            }
                                        }
                                    }
                                    repeat(7 - semana.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
            }

            // ---------- LEYENDA MODERNA ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Leyenda del ciclo y EVA",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ItemLeyenda(color = EvaAltoColor, etiqueta = "Helecho (Alto)")
                        ItemLeyenda(color = EvaMedioColor, etiqueta = "Medio")
                        ItemLeyenda(color = EvaNuloColor, etiqueta = "Nulo")
                        ItemLeyenda(color = MenstruacionColor, etiqueta = "Período")
                        ItemLeyenda(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            etiqueta = "Ventana EVA",
                            esCuadro = true
                        )
                    }
                }
            }

            AvisoEva()
        }
    }

    // ---------- MODAL BOTTOM SHEET DEL DÍA SELECCIONADO ----------
    val diaSeleccionado = seleccionado
    if (diaSeleccionado != null) {
        DetalleDiaBottomSheet(
            dia = diaSeleccionado,
            registro = estado.detalles[diaSeleccionado],
            enVentana = estado.ventana?.contiene(diaSeleccionado) == true,
            esMenstruacion = estado.diasMenstruacion.contains(diaSeleccionado),
            formato = formatoLargo,
            onCerrar = { seleccionado = null },
            onRegistrar = {
                seleccionado = null
                onRegistrarDia(diaSeleccionado)
            },
            onEditar = { reg ->
                seleccionado = null
                onEditarRegistro(reg)
            }
        )
    }
}

@Composable
private fun ItemLeyenda(color: Color, etiqueta: String, esCuadro: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (esCuadro) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, CircleShape)
            )
        }
        Spacer(Modifier.width(5.dp))
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CeldaDia(
    dia: LocalDate,
    esHoy: Boolean = false,
    esMenstruacion: Boolean = false,
    nivel: Nivel?,
    enVentana: Boolean,
    onClick: () -> Unit
) {
    val fondo = when {
        enVentana -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        esMenstruacion -> MenstruacionColor.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }
    val bordeColor = when {
        esHoy -> MaterialTheme.colorScheme.primary
        enVentana -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        esMenstruacion -> MenstruacionColor.copy(alpha = 0.45f)
        else -> Color.Transparent
    }

    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(fondo)
            .border(
                width = when {
                    esHoy -> 2.dp
                    enVentana || esMenstruacion -> 1.dp
                    else -> 0.dp
                },
                color = bordeColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dia.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (esHoy || enVentana) FontWeight.Bold else FontWeight.Medium,
            color = when {
                esHoy -> MaterialTheme.colorScheme.primary
                enVentana -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (esMenstruacion) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(MenstruacionColor, CircleShape)
                )
            }
            if (nivel != null) {
                val colorIndicator = when (nivel) {
                    Nivel.ALTO -> EvaAltoColor
                    Nivel.MEDIO -> EvaMedioColor
                    Nivel.NULO -> EvaNuloColor
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(colorIndicator, CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleDiaBottomSheet(
    dia: LocalDate,
    registro: RegistroEntity?,
    enVentana: Boolean,
    esMenstruacion: Boolean,
    formato: DateTimeFormatter,
    onCerrar: () -> Unit,
    onRegistrar: () -> Unit,
    onEditar: (RegistroEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fotoAmpliada by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = dia.format(formato).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (enVentana || esMenstruacion) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (enVentana) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Ventana fértil EVA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    if (esMenstruacion) {
                        Surface(
                            color = MenstruacionColor.copy(alpha = 0.16f),
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = MenstruacionColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Período menstrual",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MenstruacionColor
                                )
                            }
                        }
                    }
                }
            }

            if (registro == null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay observaciones registradas para este día.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                if (!dia.isAfter(LocalDate.now())) {
                    Button(
                        onClick = onRegistrar,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Registrar observación para este día")
                    }
                }
            } else {
                val nivelEnum = try { Nivel.valueOf(registro.nivel) } catch (_: Exception) { Nivel.NULO }
                val badgeColor = when (nivelEnum) {
                    Nivel.ALTO -> EvaAltoColor
                    Nivel.MEDIO -> EvaMedioColor
                    Nivel.NULO -> EvaNuloColor
                }

                Surface(
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Observación EVA: ${nivelEnum.texto}",
                        style = MaterialTheme.typography.titleSmall,
                        color = badgeColor,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                // clima del momento en que se tomo la muestra: la temperatura y
                // la humedad cambian cuanto demora en secar y que tan marcado
                // sale el helecho
                val climaTexto = ClimaRepository.describir(registro.temperatura, registro.humedad)
                if (climaTexto.isNotEmpty()) {
                    Text(
                        text = "Ambiente al registrar: $climaTexto",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (registro.notas.isNotEmpty()) {
                    Text(
                        text = "Notas: ${registro.notas}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (registro.foto.isNotEmpty()) {
                    val imagen = remember(registro.foto) { Fotos.decodificarMuestra(registro.foto, 900) }
                    if (imagen != null) {
                        Image(
                            bitmap = imagen.asImageBitmap(),
                            contentDescription = "Foto del patrón EVA",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { fotoAmpliada = registro.foto },
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { onEditar(registro) },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Editar observación")
                }
            }
        }
    }

    fotoAmpliada?.let { path ->
        VisorFotoDialog(path = path, onCerrar = { fotoAmpliada = null })
    }
}

@Composable
private fun GraficaDuracionCiclos(
    duraciones: List<Int>,
    promedio: Int?
) {
    val maxDias = (duraciones.maxOrNull() ?: 35).coerceAtLeast(35)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cycle_history_chart"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historial de duración",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                promedio?.let {
                    Text(
                        text = "Promedio: $it d",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                duraciones.forEachIndexed { idx, dias ->
                    val anomalo = dias < 21 || dias > 35
                    val fraccion = (dias.toFloat() / maxDias.toFloat()).coerceIn(0.2f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${dias}d",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (anomalo) AlertaAmbar else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height((64f * fraccion).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(
                                    if (anomalo) AlertaAmbar else MaterialTheme.colorScheme.primary
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "C${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
