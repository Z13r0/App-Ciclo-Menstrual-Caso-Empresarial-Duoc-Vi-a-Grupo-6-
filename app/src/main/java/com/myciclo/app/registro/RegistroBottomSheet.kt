package com.myciclo.app.registro

import android.Manifest
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.myciclo.app.ui.theme.EvaAltoColor
import com.myciclo.app.ui.theme.EvaMedioColor
import com.myciclo.app.ui.theme.EvaNuloColor
import com.myciclo.app.util.FechaUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroObservationSheet(
    fechaInicial: LocalDate = LocalDate.now(),
    inicioPeriodoSugerido: String = "",
    registroEditar: RegistroEntity? = null,
    onDismiss: () -> Unit,
    onGuardar: (fecha: String, inicioPeriodo: String, nivel: Nivel, notas: String, foto: String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val esEdicion = registroEditar != null

    var fecha by remember(registroEditar, fechaInicial) {
        mutableStateOf(registroEditar?.fecha ?: FechaUtils.aFormatoIso(fechaInicial))
    }
    var inicioPeriodo by remember(registroEditar, inicioPeriodoSugerido, fechaInicial) {
        mutableStateOf(
            registroEditar?.inicioPeriodo
                ?: inicioPeriodoSugerido.ifBlank { FechaUtils.aFormatoIso(fechaInicial) }
        )
    }
    var nivel by remember(registroEditar) {
        mutableStateOf(
            registroEditar?.let {
                try { Nivel.valueOf(it.nivel) } catch (_: Exception) { Nivel.NULO }
            }
        )
    }
    var notas by remember(registroEditar) { mutableStateOf(registroEditar?.notas ?: "") }
    var foto by remember(registroEditar) { mutableStateOf(registroEditar?.foto ?: "") }
    var errorValidacion by remember { mutableStateOf("") }

    var selectorFechaAbierto by remember { mutableStateOf<Boolean?>(null) } // true = fecha registro, false = inicio periodo
    var fotoAmpliada by remember { mutableStateOf<String?>(null) }

    val archivoFoto = remember { mutableStateOf(Fotos.archivoNuevo(context)) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) foto = archivoFoto.value.absolutePath
    }
    val galeria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            Fotos.copiarDesdeGaleria(context, uri)?.let { destino ->
                foto = destino.absolutePath
            }
        }
    }
    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            archivoFoto.value = Fotos.archivoNuevo(context)
            camara.launch(Fotos.uriDe(context, archivoFoto.value))
        }
    }

    val fechaParsed = FechaUtils.parsear(fecha)
    val inicioParsed = FechaUtils.parsear(inicioPeriodo)
    val formatoAmigable = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("es", "CL")) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cabecera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (esEdicion) "Editar observación EVA" else "Nueva observación EVA",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Registra tu observación diaria de forma rápida",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                }
            }

            // Selectores de fecha táctiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DateSelectorChip(
                    etiqueta = "Fecha del registro",
                    valor = fechaParsed?.format(formatoAmigable) ?: fecha,
                    enabled = !esEdicion,
                    onClick = { selectorFechaAbierto = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_fecha_chip")
                )
                DateSelectorChip(
                    etiqueta = "Inicio del período",
                    valor = inicioParsed?.format(formatoAmigable) ?: "Elegir fecha",
                    enabled = true,
                    onClick = { selectorFechaAbierto = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_inicio_chip")
                )
            }

            // Selector visual del patrón EVA
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "¿Qué patrón observaste en EVA?",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EvaPatternCard(
                        nivel = Nivel.NULO,
                        titulo = "Nulo",
                        subtitulo = "Sin cristales",
                        icono = Icons.Rounded.WaterDrop,
                        colorAcento = EvaNuloColor,
                        seleccionado = nivel == Nivel.NULO,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            nivel = Nivel.NULO
                            errorValidacion = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nivel_nulo_card")
                    )
                    EvaPatternCard(
                        nivel = Nivel.MEDIO,
                        titulo = "Medio",
                        subtitulo = "Transición",
                        icono = Icons.Rounded.BlurOn,
                        colorAcento = EvaMedioColor,
                        seleccionado = nivel == Nivel.MEDIO,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            nivel = Nivel.MEDIO
                            errorValidacion = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nivel_medio_card")
                    )
                    EvaPatternCard(
                        nivel = Nivel.ALTO,
                        titulo = "Alto",
                        subtitulo = "Helecho",
                        icono = Icons.Rounded.AutoAwesome,
                        colorAcento = EvaAltoColor,
                        seleccionado = nivel == Nivel.ALTO,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            nivel = Nivel.ALTO
                            errorValidacion = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nivel_alto_card")
                    )
                }
            }

            // Notas y síntomas
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Síntomas o notas adicionales (opcional)") },
                placeholder = { Text("Ej. Cólicos leves, cansancio, flujo...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_notas_input")
            )

            // Fotografía moderna
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Fotografía del patrón EVA (opcional)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { permisoCamara.launch(Manifest.permission.CAMERA) },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sheet_camara_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Cámara")
                    }
                    FilledTonalButton(
                        onClick = {
                            galeria.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sheet_galeria_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Galería")
                    }
                }

                if (foto.isNotEmpty()) {
                    val imagen = remember(foto) { Fotos.decodificarMuestra(foto, 900) }
                    if (imagen != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = imagen.asImageBitmap(),
                                contentDescription = "Foto del patrón EVA",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { fotoAmpliada = foto },
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { foto = "" },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Quitar fotografía",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            if (errorValidacion.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorValidacion,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val fParsed = FechaUtils.parsear(fecha)
                    val iParsed = FechaUtils.parsear(inicioPeriodo)
                    when {
                        nivel == null -> errorValidacion = "Selecciona el patrón observado en EVA."
                        fParsed == null || iParsed == null -> errorValidacion = "Selecciona fechas válidas."
                        fParsed.isAfter(LocalDate.now()) -> errorValidacion = "La fecha del registro no puede ser futura."
                        iParsed.isAfter(fParsed) -> errorValidacion = "El inicio del período no puede ser posterior al registro."
                        else -> {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onGuardar(fecha, inicioPeriodo, nivel!!, notas.trim(), foto)
                        }
                    }
                },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_guardar_button")
            ) {
                Text(
                    text = if (esEdicion) "Actualizar observación" else "Guardar observación",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    // Selector de fecha Material 3
    selectorFechaAbierto?.let { editandoFechaRegistro ->
        val fechaActual = if (editandoFechaRegistro) fechaParsed else inicioParsed
        val initialMillis = (fechaActual ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        val hoyMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= hoyMillis
            }
        )

        DatePickerDialog(
            onDismissRequest = { selectorFechaAbierto = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            val iso = FechaUtils.aFormatoIso(picked)
                            if (editandoFechaRegistro) fecha = iso else inicioPeriodo = iso
                        }
                        selectorFechaAbierto = null
                    }
                ) { Text("Seleccionar") }
            },
            dismissButton = {
                TextButton(onClick = { selectorFechaAbierto = null }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    fotoAmpliada?.let { path ->
        VisorFotoDialog(path = path, onCerrar = { fotoAmpliada = null })
    }
}

@Composable
private fun DateSelectorChip(
    etiqueta: String,
    valor: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = etiqueta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = valor,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EvaPatternCard(
    nivel: Nivel,
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    colorAcento: Color,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (seleccionado) colorAcento else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
        label = "evaBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (seleccionado) colorAcento.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        label = "evaBg"
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (seleccionado) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colorAcento.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = "$titulo $subtitulo",
                    tint = colorAcento,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun VisorFotoDialog(path: String, onCerrar: () -> Unit) {
    val bmp = remember(path) { Fotos.decodificarMuestra(path, 1400) }
    Dialog(onDismissRequest = onCerrar) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fotografía del patrón EVA",
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = onCerrar) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                    }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Fotografía en tamaño completo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("No se pudo cargar la imagen.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
