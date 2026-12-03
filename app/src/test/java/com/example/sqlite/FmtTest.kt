package com.example.sqlite

import com.example.sqlite.util.Fmt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FmtTest {
    @Test
    fun `sha256 de la clave demo`() {
        assertEquals("03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4", Fmt.sha256("1234"))
    }

    @Test
    fun `fechas validas e invalidas`() {
        assertNotNull(Fmt.inicioDia("2026-06-15"))
        assertNull(Fmt.inicioDia("2026-13-01"))
        assertNull(Fmt.inicioDia("15-06-2026"))
        assertNull(Fmt.inicioDia(""))
    }

    @Test
    fun `fin de dia es el ultimo milisegundo`() {
        val ini = Fmt.inicioDia("2026-06-15")!!
        assertEquals(ini + 86_400_000L - 1, Fmt.finDia("2026-06-15"))
    }

    @Test
    fun `formatos de km y porcentaje`() {
        assertEquals("12.3 km", Fmt.km(12.34))
        assertEquals("10.0%", Fmt.pct(10.0))
        assertEquals("—", Fmt.km(null))
    }
}
