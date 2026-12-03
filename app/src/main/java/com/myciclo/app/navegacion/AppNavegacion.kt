package com.myciclo.app.navegacion

import android.app.Application
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.myciclo.app.R
import com.myciclo.app.calendario.CalendarioScreen
import com.myciclo.app.calendario.CalendarioViewModel
import com.myciclo.app.contenido.ContenidoScreen
import com.myciclo.app.notificaciones.AjustesScreen
import com.myciclo.app.registro.RegistroEntity
import com.myciclo.app.registro.RegistroObservationSheet
import com.myciclo.app.registro.RegistroScreen
import com.myciclo.app.registro.RegistroViewModel
import java.time.LocalDate

/**
 * Navegación principal modernizada de myCiclo.
 * Incluye TopAppBar dinámica, NavigationBar / NavigationRail adaptativa,
 * botón flotante de registro rápido y hoja modal compartida.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavegacion(
    userId: String,
    esModoLocal: Boolean = true,
    onAbrirAuth: () -> Unit = {},
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val context = LocalContext.current

    val registroVm: RegistroViewModel = viewModel(
        key = "RegistroViewModel_$userId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RegistroViewModel(context.applicationContext as Application, userId) as T
            }
        }
    )
    val calendarioVm: CalendarioViewModel = viewModel(
        key = "CalendarioViewModel_$userId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalendarioViewModel(context.applicationContext as Application, userId) as T
            }
        }
    )
    val registros by registroVm.registros.collectAsState()

    var mostrarHojaRegistro by remember { mutableStateOf(false) }
    var fechaHoja by remember { mutableStateOf(LocalDate.now()) }
    var registroEditarHoja by remember { mutableStateOf<RegistroEntity?>(null) }

    val esPantallaAncha = LocalConfiguration.current.screenWidthDp >= 600

    fun irA(ruta: String) {
        if (rutaActual == ruta) return
        if (ruta == Screen.Calendario.route) {
            navController.popBackStack(Screen.Calendario.route, inclusive = false)
        } else {
            navController.navigate(ruta) {
                popUpTo(Screen.Calendario.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val tituloBarra = when (rutaActual) {
        Screen.Calendario.route -> "Mi Ciclo"
        Screen.Registro.route -> "Bitácora"
        Screen.Contenido.route -> "Aprende"
        Screen.Ajustes.route -> "Ajustes"
        else -> "myCiclo"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = tituloBarra,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    if (rutaActual == Screen.Ajustes.route) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_myciclo_mark),
                            contentDescription = "myCiclo",
                            modifier = Modifier
                                .padding(start = 14.dp)
                                .size(26.dp)
                        )
                    }
                },
                actions = {
                    if (rutaActual != Screen.Ajustes.route) {
                        IconButton(
                            onClick = { irA(Screen.Ajustes.route) },
                            modifier = Modifier.testTag("nav_ajustes_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Ajustes",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (rutaActual == Screen.Calendario.route || rutaActual == Screen.Registro.route) {
                ExtendedFloatingActionButton(
                    onClick = {
                        registroEditarHoja = null
                        fechaHoja = LocalDate.now()
                        mostrarHojaRegistro = true
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Registrar") },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_nuevo_registro")
                )
            }
        },
        bottomBar = {
            if (!esPantallaAncha && rutaActual != Screen.Ajustes.route) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val enCalendario = rutaActual == Screen.Calendario.route
                    NavigationBarItem(
                        selected = enCalendario,
                        onClick = { irA(Screen.Calendario.route) },
                        icon = {
                            Icon(
                                if (enCalendario) Icons.Filled.DateRange else Icons.Outlined.DateRange,
                                contentDescription = null
                            )
                        },
                        label = { Text("Ciclo") },
                        colors = itemColors,
                        modifier = Modifier.testTag("nav_ciclo")
                    )

                    val enRegistro = rutaActual == Screen.Registro.route
                    NavigationBarItem(
                        selected = enRegistro,
                        onClick = { irA(Screen.Registro.route) },
                        icon = {
                            Icon(
                                if (enRegistro) Icons.Filled.EditNote else Icons.Outlined.EditNote,
                                contentDescription = null
                            )
                        },
                        label = { Text("Bitácora") },
                        colors = itemColors,
                        modifier = Modifier.testTag("nav_bitacora")
                    )

                    val enContenido = rutaActual == Screen.Contenido.route
                    NavigationBarItem(
                        selected = enContenido,
                        onClick = { irA(Screen.Contenido.route) },
                        icon = {
                            Icon(
                                if (enContenido) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null
                            )
                        },
                        label = { Text("Aprende") },
                        colors = itemColors,
                        modifier = Modifier.testTag("nav_aprende")
                    )
                }
            }
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (esPantallaAncha && rutaActual != Screen.Ajustes.route) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val enCalendario = rutaActual == Screen.Calendario.route
                    NavigationRailItem(
                        selected = enCalendario,
                        onClick = { irA(Screen.Calendario.route) },
                        icon = {
                            Icon(
                                if (enCalendario) Icons.Filled.DateRange else Icons.Outlined.DateRange,
                                contentDescription = null
                            )
                        },
                        label = { Text("Ciclo") }
                    )
                    val enRegistro = rutaActual == Screen.Registro.route
                    NavigationRailItem(
                        selected = enRegistro,
                        onClick = { irA(Screen.Registro.route) },
                        icon = {
                            Icon(
                                if (enRegistro) Icons.Filled.EditNote else Icons.Outlined.EditNote,
                                contentDescription = null
                            )
                        },
                        label = { Text("Bitácora") }
                    )
                    val enContenido = rutaActual == Screen.Contenido.route
                    NavigationRailItem(
                        selected = enContenido,
                        onClick = { irA(Screen.Contenido.route) },
                        icon = {
                            Icon(
                                if (enContenido) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null
                            )
                        },
                        label = { Text("Aprende") }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Calendario.route,
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    composable(Screen.Calendario.route) {
                        CalendarioScreen(
                            userId = userId,
                            onRegistrarDia = { dia ->
                                registroEditarHoja = null
                                fechaHoja = dia
                                mostrarHojaRegistro = true
                            },
                            onEditarRegistro = { reg ->
                                registroEditarHoja = reg
                                mostrarHojaRegistro = true
                            },
                            onIrAGuias = { irA(Screen.Contenido.route) },
                            vm = calendarioVm
                        )
                    }
                    composable(Screen.Registro.route) {
                        RegistroScreen(
                            userId = userId,
                            onAbrirNuevoRegistro = {
                                registroEditarHoja = null
                                fechaHoja = LocalDate.now()
                                mostrarHojaRegistro = true
                            },
                            vm = registroVm
                        )
                    }
                    composable(Screen.Contenido.route) {
                        ContenidoScreen()
                    }
                    composable(Screen.Ajustes.route) {
                        AjustesScreen(
                            esModoLocal = esModoLocal,
                            onAbrirAuth = onAbrirAuth,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }

    if (mostrarHojaRegistro) {
        RegistroObservationSheet(
            fechaInicial = fechaHoja,
            inicioPeriodoSugerido = registros.firstOrNull()?.inicioPeriodo ?: "",
            registroEditar = registroEditarHoja,
            onDismiss = { mostrarHojaRegistro = false },
            onGuardar = { fecha, inicioPeriodo, nivel, notas, foto ->
                registroVm.guardar(fecha, inicioPeriodo, nivel, notas, foto)
                mostrarHojaRegistro = false
            }
        )
    }
}