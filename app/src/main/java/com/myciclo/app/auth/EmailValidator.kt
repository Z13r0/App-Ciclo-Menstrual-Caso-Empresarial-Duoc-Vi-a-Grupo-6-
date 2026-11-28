package com.myciclo.app.auth

import android.util.Patterns
import java.util.Locale

/**
 * Valida que el correo tenga formato estándar y pertenezca exclusivamente
 * a los dominios autorizados para el uso de myCiclo.
 */
object EmailValidator {

    val DOMINIOS_PERMITIDOS: Set<String> = setOf(
        "gmail.com",
        "outlook.com",
        "hotmail.com",
        "duocuc.cl"
    )

    const val MENSAJE_DOMINIOS_PERMITIDOS =
        "Solo se permiten correos @gmail.com, @outlook.com, @hotmail.com o @duocuc.cl."

    private val REGEX_LOCAL_PART = Regex("^[a-z0-9._%+-]+$")

    fun normalizar(email: String): String = email.trim().lowercase(Locale.ROOT)

    fun esDominioPermitido(email: String): Boolean {
        val limpio = normalizar(email)
        val partes = limpio.split('@')
        if (partes.size != 2) return false
        return partes[1] in DOMINIOS_PERMITIDOS
    }

    /**
     * Devuelve `null` si el correo es válido y pertenece a un dominio permitido,
     * o un mensaje descriptivo de error en caso contrario.
     */
    fun validar(email: String): String? {
        val limpio = normalizar(email)
        if (limpio.isEmpty()) {
            return "Ingresa un correo electrónico."
        }

        val partes = limpio.split('@')
        if (partes.size != 2) {
            return "Ingresa un correo electrónico válido."
        }

        val local = partes[0]
        val dominio = partes[1]

        val localValido = local.isNotEmpty() &&
            local.length <= 64 &&
            !local.startsWith('.') &&
            !local.endsWith('.') &&
            !local.contains("..") &&
            REGEX_LOCAL_PART.matches(local)

        val patronAndroidValido = runCatching {
            Patterns.EMAIL_ADDRESS?.matcher(limpio)?.matches() != false
        }.getOrDefault(true)

        if (!localValido || dominio.isEmpty() || !patronAndroidValido) {
            return "Ingresa un correo electrónico válido."
        }

        if (dominio !in DOMINIOS_PERMITIDOS) {
            return MENSAJE_DOMINIOS_PERMITIDOS
        }

        return null
    }
}
