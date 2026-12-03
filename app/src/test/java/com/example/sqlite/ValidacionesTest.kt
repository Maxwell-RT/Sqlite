package com.example.sqlite

import com.example.sqlite.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {
    @Test
    fun `acepta patentes chilenas antiguas y nuevas`() {
        assertTrue(Validaciones.patenteValida("AB1234"))
        assertTrue(Validaciones.patenteValida("ab-12 34"))
        assertTrue(Validaciones.patenteValida("BCDF12"))
        assertTrue(Validaciones.patenteValida("bc·df·12"))
    }

    @Test
    fun `rechaza patentes mal formadas`() {
        assertFalse(Validaciones.patenteValida(""))
        assertFalse(Validaciones.patenteValida("A1234"))
        assertFalse(Validaciones.patenteValida("ABCD123"))
        assertFalse(Validaciones.patenteValida("BCAF12"))
    }

    @Test
    fun `normaliza la patente`() {
        assertEquals("AB1234", Validaciones.normalizarPatente(" ab-12.34 "))
    }

    @Test
    fun `usuario de acceso`() {
        assertTrue(Validaciones.usuarioValido("tecnico1"))
        assertTrue(Validaciones.usuarioValido("m.perez"))
        assertFalse(Validaciones.usuarioValido("ab"))
        assertFalse(Validaciones.usuarioValido("juan perez"))
    }

    @Test
    fun `clave minima de 4 caracteres`() {
        assertTrue(Validaciones.claveValida("1234"))
        assertFalse(Validaciones.claveValida("123"))
    }

    @Test
    fun `el kilometraje no puede retroceder`() {
        assertTrue(Validaciones.kmValido(1000, 1000))
        assertTrue(Validaciones.kmValido(1010, 1000))
        assertFalse(Validaciones.kmValido(999, 1000))
        assertFalse(Validaciones.kmValido(null, 0))
    }

    @Test
    fun `consumo del vehiculo en rango`() {
        assertTrue(Validaciones.consumoValido(9.5))
        assertFalse(Validaciones.consumoValido(0.0))
        assertFalse(Validaciones.consumoValido(80.0))
    }
}
