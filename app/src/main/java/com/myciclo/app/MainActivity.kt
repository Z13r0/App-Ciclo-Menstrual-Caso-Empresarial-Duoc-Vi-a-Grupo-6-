package com.myciclo.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.myciclo.app.auth.AuthRepository
import com.myciclo.app.auth.AuthScreen
import com.myciclo.app.navegacion.AppNavegacion
import com.myciclo.app.notificaciones.AjustesPreferences
import com.myciclo.app.notificaciones.NotificacionHelper
import com.myciclo.app.registro.RegistroDao
import com.myciclo.app.ui.theme.MyCicloTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var auth: AuthRepository
    private lateinit var prefs: AjustesPreferences

    private val autenticado = mutableStateOf(false)
    private val esModoLocal = mutableStateOf(false)
    private val cargandoSesion = mutableStateOf(true)
    private val userId = mutableStateOf<String?>(null)
    private val restableciendoPassword = mutableStateOf(false)

    private val permisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            NotificacionHelper.sincronizarNotificacion(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        auth = AuthRepository(this)
        prefs = AjustesPreferences(this)

        if (intent?.data != null) {
            auth.acceptCallback(intent.data!!)
        }
        restableciendoPassword.value = auth.passwordResetPending()

        lifecycleScope.launch {
            if (hayAuthConfigurada()) {
                val sesionValida = auth.restoreSession()
                if (sesionValida && !restableciendoPassword.value) {
                    autenticado.value = true
                    esModoLocal.value = false
                    userId.value = auth.currentUserId()
                    if (userId.value != null) {
                        auth.claimLegacyRecordsIfNeeded()
                    }
                    cargandoSesion.value = false
                    return@launch
                }
            }

            if (prefs.modoLocalAceptado && !restableciendoPassword.value) {
                userId.value = RegistroDao.LEGACY_USER_ID
                esModoLocal.value = true
                autenticado.value = true
            }
            cargandoSesion.value = false
        }

        NotificacionHelper.crearCanal(this)
        pedirPermisoYProgramar()

        setContent {
            MyCicloTheme {
                when {
                    cargandoSesion.value -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    autenticado.value && userId.value != null -> {
                        AppNavegacion(
                            userId = userId.value!!,
                            esModoLocal = esModoLocal.value,
                            onAbrirAuth = {
                                prefs.modoLocalAceptado = false
                                esModoLocal.value = false
                                autenticado.value = false
                                userId.value = null
                            },
                            onLogout = {
                                lifecycleScope.launch {
                                    auth.logout()
                                    prefs.modoLocalAceptado = false
                                    esModoLocal.value = false
                                    autenticado.value = false
                                    userId.value = null
                                }
                            }
                        )
                    }

                    else -> {
                        AuthScreen(
                            repository = auth,
                            resetPassword = restableciendoPassword.value,
                            onContinueLocal = {
                                prefs.modoLocalAceptado = true
                                userId.value = RegistroDao.LEGACY_USER_ID
                                esModoLocal.value = true
                                autenticado.value = true
                            },
                            onAuthenticated = {
                                lifecycleScope.launch {
                                    auth.claimLegacyRecordsIfNeeded()
                                    prefs.modoLocalAceptado = false
                                    esModoLocal.value = false
                                    userId.value = auth.currentUserId()
                                    autenticado.value = userId.value != null
                                    restableciendoPassword.value = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.data != null && auth.acceptCallback(intent.data!!)) {
            userId.value = auth.currentUserId()
            esModoLocal.value = false
            restableciendoPassword.value = auth.passwordResetPending()
            autenticado.value = userId.value != null && !restableciendoPassword.value
        }
    }

    private fun hayAuthConfigurada(): Boolean =
        BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private fun pedirPermisoYProgramar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    NotificacionHelper.sincronizarNotificacion(this)
                }
                else -> {
                    permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            NotificacionHelper.sincronizarNotificacion(this)
        }
    }
}