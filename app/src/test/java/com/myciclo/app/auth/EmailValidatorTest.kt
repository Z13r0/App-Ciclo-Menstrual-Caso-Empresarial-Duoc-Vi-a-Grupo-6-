package com.myciclo.app.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {

    @Test
    fun aceptaTodosLosDominiosPermitidosSinImportarMayusculasOEspacios() {
        val correosValidos = listOf(
            "usuaria@gmail.com",
            "  Nombre.Apellido+1@GMAIL.COM ",
            "cuenta@outlook.com",
            "CUENTA@OUTLOOK.COM",
            "usuaria_eva@hotmail.com",
            "estudiante@duocuc.cl",
            "alum.na@DuocUC.cl"
        )

        correosValidos.forEach { correo ->
            assertNull("Debió aceptar $correo", EmailValidator.validar(correo))
            assertTrue("Dominio debió ser permitido para $correo", EmailValidator.esDominioPermitido(correo))
        }
    }

    @Test
    fun rechazaDominiosNoAutorizadosEIntentosDeSuplantacion() {
        val correosBloqueados = listOf(
            "usuaria@yahoo.com",
            "usuaria@icloud.com",
            "usuaria@live.com",
            "usuaria@proton.me",
            "usuaria@gmail.cl",
            "usuaria@fakegmail.com",
            "usuaria@sub.gmail.com",
            "usuaria@mi-duocuc.cl",
            "usuaria@empresa.com"
        )

        correosBloqueados.forEach { correo ->
            val error = EmailValidator.validar(correo)
            assertEquals("Mensaje incorrecto para $correo", EmailValidator.MENSAJE_DOMINIOS_PERMITIDOS, error)
            assertFalse("No debió permitir $correo", EmailValidator.esDominioPermitido(correo))
        }
    }

    @Test
    fun rechazaCorreosVaciosOConFormatoInvalido() {
        val formatosInvalidos = listOf(
            "",
            "   ",
            "sin-arroba",
            "@gmail.com",
            ".nombre@gmail.com",
            "nombre.@gmail.com",
            "a..b@outlook.com",
            "nombre con espacio@hotmail.com",
            "dos@@duocuc.cl"
        )

        formatosInvalidos.forEach { correo ->
            assertNotNull("Debió rechazar formato inválido '$correo'", EmailValidator.validar(correo))
        }
    }
}
