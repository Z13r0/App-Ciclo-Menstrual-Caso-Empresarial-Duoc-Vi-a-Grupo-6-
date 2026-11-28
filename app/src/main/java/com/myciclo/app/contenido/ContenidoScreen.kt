package com.myciclo.app.contenido

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myciclo.app.notificaciones.NotificacionHelper
import com.myciclo.app.ui.componentes.AvisoEva
import kotlinx.coroutines.launch

private data class PasoGuiaApp(
    val numero: Int,
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector
)

private val pasosGuiaRapida = listOf(
    PasoGuiaApp(
        numero = 1,
        titulo = "Toma la muestra",
        descripcion = "Coloca una pequeña gota de saliva limpia sobre el portaobjeto antes de comer o beber.",
        icono = Icons.Rounded.WaterDrop
    ),
    PasoGuiaApp(
        numero = 2,
        titulo = "Espera el secado",
        descripcion = "Deja secar la muestra por completo (aprox. 60 min) para que cristalicen las sales.",
        icono = Icons.Rounded.HourglassBottom
    ),
    PasoGuiaApp(
        numero = 3,
        titulo = "Observa en EVA",
        descripcion = "Enciende la luz del dispositivo EVA y enfoca con el aumento 50x para ver el patrón.",
        icono = Icons.Rounded.Visibility
    ),
    PasoGuiaApp(
        numero = 4,
        titulo = "Registra en myCiclo",
        descripcion = "Guarda si viste Nulo, Medio o Helecho para calcular tu ventana fértil y regularidad.",
        icono = Icons.Rounded.EditNote
    )
)

/**
 * Pantalla de Contenido Educativo rediseñada.
 * Incluye carrusel de guía rápida en 4 pasos, carrusel de Preguntas Frecuentes (FAQ) con detalle modal,
 * buscador y filtros por categoría.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoScreen(vm: ContenidoViewModel = viewModel()) {
    val context = LocalContext.current
    val estado by vm.estado.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    val categoriaFiltro by vm.categoriaFiltro.collectAsState()
    val favoritasIds by vm.favoritasIds.collectAsState()
    val soloFavoritas by vm.soloFavoritas.collectAsState()

    var mostrarAjustesNotif by remember { mutableStateOf(false) }
    var faqSeleccionada by remember { mutableStateOf<Guia?>(null) }

    val categoriasEstaticas = listOf("Manual", "Educación", "Preguntas frecuentes")
    val scrollFiltros = rememberScrollState()
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val e = estado) {
            is ContenidoEstado.Cargando -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text("Cargando guías educativas...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            is ContenidoEstado.Listo -> {
                val faqs = remember(e.guias) {
                    val filtradasFaq = e.guias.filter {
                        it.categoria.contains("frecuentes", ignoreCase = true) ||
                            it.titulo.contains("?")
                    }
                    filtradasFaq.ifEmpty { e.guias.take(3) }
                }

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Cabecera rápida + acceso notificación
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Guía rápida de EVA",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Desliza para aprender el paso a paso",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { mostrarAjustesNotif = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Ajustes de Notificación",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // CARRUSEL 1: Guía rápida de la app en 4 pasos
                    item {
                        val pagerState = rememberPagerState(pageCount = { pasosGuiaRapida.size })

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalPager(
                                state = pagerState,
                                contentPadding = PaddingValues(start = 16.dp, end = 48.dp),
                                pageSpacing = 12.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guia_pasos_carousel")
                            ) { page ->
                                val paso = pasosGuiaRapida[page]
                                TarjetaPasoCarrusel(
                                    paso = paso,
                                    totalPasos = pasosGuiaRapida.size,
                                    onSiguiente = {
                                        scope.launch {
                                            val next = (page + 1) % pasosGuiaRapida.size
                                            pagerState.animateScrollToPage(next)
                                        }
                                    }
                                )
                            }

                            // Indicador de píldora animado
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(pasosGuiaRapida.size) { index ->
                                    val activo = pagerState.currentPage == index
                                    val ancho by animateDpAsState(
                                        targetValue = if (activo) 22.dp else 8.dp,
                                        label = "dotWidth"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .height(8.dp)
                                            .width(ancho)
                                            .clip(CircleShape)
                                            .background(
                                                if (activo) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // CARRUSEL 2: Preguntas frecuentes (FAQ)
                    if (faqs.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.HelpOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Preguntas frecuentes",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                val faqPager = rememberPagerState(pageCount = { faqs.size })
                                HorizontalPager(
                                    state = faqPager,
                                    contentPadding = PaddingValues(start = 16.dp, end = 64.dp),
                                    pageSpacing = 12.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("faq_carousel")
                                ) { idx ->
                                    val faq = faqs[idx]
                                    TarjetaFaqCarrusel(
                                        guia = faq,
                                        esFavorita = favoritasIds.contains(faq.id),
                                        onClick = { faqSeleccionada = faq }
                                    )
                                }
                            }
                        }
                    }

                    // Buscador y filtros del catálogo completo
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Explora todas las guías",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            OutlinedTextField(
                                value = busqueda,
                                onValueChange = { vm.actualizarBusqueda(it) },
                                placeholder = { Text("Buscar en las guías educativas...") },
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
                                    .testTag("guias_search_input"),
                                singleLine = true
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(scrollFiltros),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = categoriaFiltro == null && !soloFavoritas,
                                    onClick = {
                                        vm.actualizarCategoria(null)
                                        if (soloFavoritas) vm.toggleSoloFavoritas()
                                    },
                                    label = { Text("Todas") }
                                )
                                FilterChip(
                                    selected = soloFavoritas,
                                    onClick = { vm.toggleSoloFavoritas() },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text("Favoritas (${favoritasIds.size})") }
                                )
                                categoriasEstaticas.forEach { cat ->
                                    FilterChip(
                                        selected = categoriaFiltro?.equals(cat, ignoreCase = true) == true && !soloFavoritas,
                                        onClick = {
                                            val seleccionada = if (categoriaFiltro?.equals(cat, ignoreCase = true) == true) null else cat
                                            vm.actualizarCategoria(seleccionada)
                                            if (soloFavoritas) vm.toggleSoloFavoritas()
                                        },
                                        label = { Text(cat) }
                                    )
                                }
                            }

                            if (e.sinConexion) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Modo sin conexión: mostrando guías locales.",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        TextButton(onClick = { vm.cargar() }) {
                                            Text("Reintentar")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (e.guias.isEmpty()) {
                        item {
                            Text(
                                text = if (soloFavoritas) {
                                    "Aún no tienes guías marcadas como favoritas. Toca la estrella en cualquier guía para guardarla."
                                } else {
                                    "No se encontraron guías que coincidan con tu búsqueda."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    } else {
                        items(e.guias, key = { it.id }) { guia ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                TarjetaGuia(
                                    guia = guia,
                                    esFavorita = favoritasIds.contains(guia.id),
                                    onToggleFavorita = { vm.toggleFavorita(guia.id) }
                                )
                            }
                        }
                    }

                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            AvisoEva()
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet de FAQ seleccionada
    faqSeleccionada?.let { faq ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val esFav = favoritasIds.contains(faq.id)

        ModalBottomSheet(
            onDismissRequest = { faqSeleccionada = null },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = faq.categoria,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    IconButton(onClick = { vm.toggleFavorita(faq.id) }) {
                        Icon(
                            imageVector = if (esFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Marcar favorita",
                            tint = if (esFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = faq.titulo,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider()
                Text(
                    text = faq.contenido,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { faqSeleccionada = null },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Entendido")
                }
            }
        }
    }

    if (mostrarAjustesNotif) {
        AlertDialog(
            onDismissRequest = { mostrarAjustesNotif = false },
            title = { Text("Recordatorio diario EVA") },
            text = {
                Text("Puedes activar o desactivar rápidamente la alerta diaria desde aquí o configurar la hora exacta en Ajustes.")
            },
            confirmButton = {
                TextButton(onClick = {
                    NotificacionHelper.sincronizarNotificacion(context)
                    mostrarAjustesNotif = false
                }) { Text("Reactivar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    NotificacionHelper.cancelarRecordatorio(context)
                    mostrarAjustesNotif = false
                }) { Text("Desactivar") }
            }
        )
    }
}

@Composable
private fun TarjetaPasoCarrusel(
    paso: PasoGuiaApp,
    totalPasos: Int,
    onSiguiente: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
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
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "Paso ${paso.numero} de $totalPasos",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = paso.icono,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = paso.titulo,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )

                Text(
                    text = paso.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    minLines = 2
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        onClick = onSiguiente,
                        color = Color.White.copy(alpha = 0.22f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (paso.numero == totalPasos) "Volver al paso 1" else "Siguiente",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaFaqCarrusel(
    guia: Guia,
    esFavorita: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = guia.categoria,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = if (esFavorita) Icons.Rounded.Star else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = guia.titulo,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = guia.contenido,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Tocar para leer respuesta →",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TarjetaGuia(
    guia: Guia,
    esFavorita: Boolean = false,
    onToggleFavorita: () -> Unit = {}
) {
    var abierta by remember { mutableStateOf(false) }
    val rotacionFlecha by animateFloatAsState(
        targetValue = if (abierta) 180f else 0f,
        label = "arrowRotation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { abierta = !abierta },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = guia.categoria,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorita) {
                        Icon(
                            imageVector = if (esFavorita) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Favorita",
                            tint = if (esFavorita) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = if (abierta) "Contraer" else "Expandir",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.rotate(rotacionFlecha)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = guia.titulo,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            AnimatedVisibility(visible = abierta) {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text(
                        text = guia.contenido,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
