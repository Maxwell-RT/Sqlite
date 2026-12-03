package com.example.sqlite

import com.example.sqlite.data.TipoVehiculo
import com.example.sqlite.util.CalculadoraCostos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculadoraCostosTest {
    private val tramos = mapOf((1L to 2L) to 6.0, (2L to 3L) to 3.0, (1L to 3L) to 5.0)
    private val tramo: (Long, Long) -> Double? = { a, b -> tramos[a to b] ?: tramos[b to a] }

    @Test
    fun `la cadena pasa por las paradas antes del destino`() {
        assertEquals(listOf(1L, 2L, 3L), CalculadoraCostos.cadena(1, listOf(2), 3))
    }

    @Test
    fun `suma los tramos oficiales en ambos sentidos`() {
        assertEquals(9.0, CalculadoraCostos.distanciaOficial(listOf(1L, 2L, 3L), tramo)!!, 0.0001)
        assertEquals(9.0, CalculadoraCostos.distanciaOficial(listOf(3L, 2L, 1L), tramo)!!, 0.0001)
    }

    @Test
    fun `sin tramo registrado no hay distancia oficial`() {
        assertNull(CalculadoraCostos.distanciaOficial(listOf(1L, 99L), tramo))
    }

    @Test
    fun `desviacion porcentual respecto de la distancia oficial`() {
        assertEquals(50.0, CalculadoraCostos.desviacionPct(15.0, 10.0)!!, 0.0001)
        assertNull(CalculadoraCostos.desviacionPct(15.0, null))
        assertNull(CalculadoraCostos.desviacionPct(15.0, 0.0))
    }

    @Test
    fun `costo vehiculo empresa usa litros consumidos`() {
        assertEquals(2800.0, CalculadoraCostos.costo(19.0, TipoVehiculo.EMPRESA, 9.5, 1250.0, 300), 0.0001)
    }

    @Test
    fun `costo vehiculo particular usa valor por km`() {
        assertEquals(5460.0, CalculadoraCostos.costo(18.0, TipoVehiculo.PARTICULAR, 12.0, 220.0, 1500), 0.0001)
    }

    @Test
    fun `redondea a dos decimales`() {
        assertEquals(789.47, CalculadoraCostos.redondear2(789.4736), 0.0)
    }
}
