package com.myciclo.app.registro

import android.app.Application
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myciclo.app.ui.componentes.AvisoEva
import com.myciclo.app.ui.theme.EvaAltoColor
import com.myciclo.app.ui.theme.EvaMedioColor
import com.myciclo.app.ui.theme.EvaNuloColor
import com.myciclo.app.util.FechaUtils
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pantalla Bitácora dedicada al historial de observaciones EVA con búsqueda, filtros por nivel
 * y apertura del formulario modal para crear o editar registros.
 */
@Composable
fun RegistroScreen(
    userId: String = "",
    onAbrirNuevoRegistro: () -> Unit = {},
    vm: RegistroViewModel = run {
        val context = LocalContext.current
        viewModel(
            key = "RegistroViewModel_$userId",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RegistroViewModel(context.applicationContext as Application, userId) as T
                }
            }
        )
    }
) {
    val registros by vm.registros.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    val filtroNivel by vm.filtroNivel.collectAsState()
    val mensaje by vm.mensaje.collectAsState()

    var registroAEditar by remember { mutableStateOf<RegistroEntity?>(null) }
    var fotoAmpliada by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mensaje) {
        if (mensaje.isNotEmpty()) {
            delay(2500)
            vm.limpiarMensaje()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mensaje de estado
            AnimatedVisibility(visible = mensaje.isNotEmpty()) {
                Surface(
                    color = if (mensaje.startsWith("Error")) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (mensaje.startsWith("Error")) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Barra de búsqueda moderna
            OutlinedTextField(
                value = busqueda,
                onValueChange = { vm.actualizarBusqueda(it) },
                placeholder = { Text("Buscar por notas o fecha...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { vm.actualizarBusqueda("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bitacora_search_input"),
                singleLine = true
            )

            // Filtros por nivel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filtroNivel == null,
                    onClick = { vm.actualizarFiltroNivel(null) },
                    label = { Text("Todos (${registros.size})") }
                )
                Nivel.entries.forEach { n ->
                    FilterChip(
                        selected = filtroNivel == n,
                        onClick = { vm.actualizarFiltroNivel(if (filtroNivel == n) null else n) },
                        label = { Text(n.texto) }
                    )
                }
            }

            if (registros.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = if (busqueda.isBlank() && filtroNivel == null) {
                                "Tu bitácora está vacía"
                            } else {
                                "Sin coincidencias"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (busqueda.isBlank() && filtroNivel == null) {
                                "Registra tu primera observación EVA para comenzar a ver tu historial y ventana fértil."
                            } else {
                                "Prueba cambiando los filtros o el texto de búsqueda."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (busqueda.isBlank() && filtroNivel == null) {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onAbrirNuevoRegistro,
                                shape = CircleShape
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Registrar observación")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(registros, key = { it.fecha }) { reg ->
                        CardRegistro(
                            registro = reg,
                            onEditar = { registroAEditar = reg },
                            onBorrar = { vm.borrar(reg.fecha) },
                            onVerFoto = { path -> fotoAmpliada = path }
                        )
                    }
                    item {
                        Spacer(Modifier.height(4.dp))
                        AvisoEva()
                    }
                }
            }
        }
    }

    registroAEditar?.let { reg ->
        RegistroObservationSheet(
            registroEditar = reg,
            onDismiss = { registroAEditar = null },
            onGuardar = { fecha, inicioPeriodo, nivel, notas, foto ->
                vm.guardar(fecha, inicioPeriodo, nivel, notas, foto)
                registroAEditar = null
            }
        )
    }

    fotoAmpliada?.let { path ->
        VisorFotoDialog(path = path, onCerrar = { fotoAmpliada = null })
    }
}

@Composable
private fun CardRegistro(
    registro: RegistroEntity,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    onVerFoto: (String) -> Unit
) {
    var confirmarBorrado by remember { mutableStateOf(false) }
    val nivelEnum = try { Nivel.valueOf(registro.nivel) } catch (_: Exception) { Nivel.NULO }

    val badgeColor = when (nivelEnum) {
        Nivel.ALTO -> EvaAltoColor
        Nivel.MEDIO -> EvaMedioColor
        Nivel.NULO -> EvaNuloColor
    }

    val formatoBonito = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("es", "CL")) }
    val fechaLegible = remember(registro.fecha) {
        FechaUtils.parsear(registro.fecha)?.format(formatoBonito) ?: registro.fecha
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEditar() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Acento lateral de nivel EVA
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = fechaLegible,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = badgeColor.copy(alpha = 0.16f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = nivelEnum.texto,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (registro.notas.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = registro.notas,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (registro.foto.isNotBlank()) {
                val thumbnail = remember(registro.foto) { Fotos.decodificarMuestra(registro.foto, 200) }
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = "Ver foto",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onVerFoto(registro.foto) },
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(6.dp))
                }
            }

            IconButton(onClick = onEditar) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = { confirmarBorrado = true }) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Borrar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Eliminar registro?") },
            text = {
                Text("Se eliminará la observación del $fechaLegible. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onBorrar()
                    confirmarBorrado = false
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}
