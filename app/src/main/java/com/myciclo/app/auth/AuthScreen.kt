package com.myciclo.app.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.myciclo.app.R
import kotlinx.coroutines.launch

/**
 * Pantalla de autenticación rediseñada de myCiclo.
 * Incluye selector segmentado, validación inline, toggle de contraseña y acceso en modo local privado.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    repository: AuthRepository,
    resetPassword: Boolean = false,
    onContinueLocal: () -> Unit = {},
    onAuthenticated: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var creandoCuenta by remember { mutableStateOf(false) }
    var mostrarPassword by remember { mutableStateOf(false) }
    var nuevaPassword by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esErrorMensaje by remember { mutableStateOf(false) }
    var procesando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val errorEmailInline = remember(email) {
        if (email.isBlank()) null else EmailValidator.validar(email)
    }
    val emailValido = errorEmailInline == null
    val passwordValida = password.isBlank() || password.length >= 8

    fun ejecutar(accion: suspend () -> AuthResult) {
        scope.launch {
            procesando = true
            mensaje = ""
            esErrorMensaje = false
            when (val resultado = accion()) {
                is AuthResult.Success -> {
                    mensaje = resultado.message
                    esErrorMensaje = false
                    if (resetPassword) {
                        repository.clearPasswordResetPending()
                        onAuthenticated()
                    } else if (repository.hasSession()) {
                        onAuthenticated()
                    }
                }
                is AuthResult.Error -> {
                    mensaje = resultado.message
                    esErrorMensaje = true
                }
            }
            procesando = false
        }
    }

    fun enviarFormulario() {
        if (procesando) return
        if (!resetPassword) {
            val errorEmail = EmailValidator.validar(email)
            if (errorEmail != null) {
                mensaje = errorEmail
                esErrorMensaje = true
                return
            }
            if (password.length < 8) {
                mensaje = "La contraseña debe tener al menos 8 caracteres."
                esErrorMensaje = true
                return
            }
            if (!AuthConfig.enabled) {
                mensaje = "El inicio de sesión en la nube no está configurado en esta compilación. Toca \"Continuar sin cuenta (Modo local)\" para usar la app de inmediato."
                esErrorMensaje = false
                return
            }
        }
        ejecutar {
            when {
                resetPassword -> repository.updatePassword(nuevaPassword)
                creandoCuenta -> repository.signUp(email, password)
                else -> repository.signIn(email, password)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Emblema superior
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_myciclo_mark),
                    contentDescription = "Emblema myCiclo",
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "myCiclo",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (resetPassword) {
                    "Crea una nueva contraseña para continuar."
                } else {
                    "Tu bitácora íntima, clara y segura."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            // Tarjeta principal de formulario
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!resetPassword) {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_mode_segmented")
                        ) {
                            SegmentedButton(
                                selected = !creandoCuenta,
                                onClick = {
                                    creandoCuenta = false
                                    mensaje = ""
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("Iniciar sesión", maxLines = 1)
                            }
                            SegmentedButton(
                                selected = creandoCuenta,
                                onClick = {
                                    creandoCuenta = true
                                    mensaje = ""
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("Crear cuenta", maxLines = 1)
                            }
                        }
                    }

                    if (resetPassword) {
                        OutlinedTextField(
                            value = nuevaPassword,
                            onValueChange = { nuevaPassword = it },
                            label = { Text("Nueva contraseña") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                                    Icon(
                                        imageVector = if (mostrarPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Mostrar contraseña"
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Correo electrónico") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            isError = !emailValido,
                            supportingText = {
                                Text(
                                    errorEmailInline
                                        ?: "Dominios permitidos: @gmail.com, @outlook.com, @hotmail.com, @duocuc.cl"
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { mostrarPassword = !mostrarPassword }) {
                                    Icon(
                                        imageVector = if (mostrarPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (mostrarPassword) "Ocultar contraseña" else "Mostrar contraseña"
                                    )
                                }
                            },
                            singleLine = true,
                            isError = !passwordValida,
                            supportingText = if (!passwordValida) {
                                { Text("Mínimo 8 caracteres") }
                            } else null,
                            shape = RoundedCornerShape(14.dp),
                            visualTransformation = if (mostrarPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { enviarFormulario() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        if (!creandoCuenta) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        val errorEmail = EmailValidator.validar(email)
                                        if (errorEmail != null) {
                                            mensaje = errorEmail
                                            esErrorMensaje = true
                                        } else if (!AuthConfig.enabled) {
                                            mensaje = "La recuperación en la nube requiere configurar Supabase. Usa el modo local debajo para entrar ahora."
                                            esErrorMensaje = false
                                        } else {
                                            ejecutar { repository.recover(email) }
                                        }
                                    },
                                    enabled = !procesando
                                ) {
                                    Text("¿Olvidaste tu contraseña?")
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { enviarFormulario() },
                        enabled = !procesando,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (procesando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            text = when {
                                resetPassword -> "Guardar contraseña"
                                creandoCuenta -> "Crear cuenta"
                                else -> "Iniciar sesión"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    AnimatedVisibility(visible = mensaje.isNotBlank()) {
                        Surface(
                            color = if (esErrorMensaje) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_status_banner")
                        ) {
                            Text(
                                text = mensaje,
                                color = if (esErrorMensaje) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            if (!resetPassword) {
                Spacer(Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onContinueLocal,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_local_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Continuar sin cuenta (Modo local)")
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Tus registros de salud son privados y permanecen bajo tu control.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}