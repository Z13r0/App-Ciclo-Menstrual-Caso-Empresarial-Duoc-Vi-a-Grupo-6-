package com.myciclo.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FechaUtilsTest {

    @Test
    fun parseaFormatoIsoYLatinoCorrectamente() {
        assertEquals(LocalDate.of(2026, 11, 16), FechaUtils.parsear("2026-11-16"))
        assertEquals(LocalDate.of(2026, 11, 16), FechaUtils.parsear("16/11/2026"))
        assertTrue(FechaUtils.esValida("2026-11-16"))
        assertTrue(FechaUtils.esValida("16/11/2026"))
    }

    @Test
    fun rechazaFechasInvalidasOVacias() {
        assertNull(FechaUtils.parsear(""))
        assertNull(FechaUtils.parsear("31/02/2026"))
        assertFalse(FechaUtils.esValida("no-es-fecha"))
    }

    @Test
    fun formateaIsoYDisplay() {
        val fecha = LocalDate.of(2026, 5, 4)
        assertEquals("2026-05-04", FechaUtils.aFormatoIso(fecha))
        assertEquals("04/05/2026", FechaUtils.aFormatoDisplay(fecha))
    }
}
