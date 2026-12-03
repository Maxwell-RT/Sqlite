package com.example.sqlite

import com.example.sqlite.data.Catalogo
import com.example.sqlite.data.Centro
import com.example.sqlite.data.EstadoTraslado
import com.example.sqlite.data.ReporteBuilder
import com.example.sqlite.data.TipoVehiculo
import com.example.sqlite.data.Traslado
import com.example.sqlite.data.Usuario
import com.example.sqlite.data.Vehiculo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReporteBuilderTest {
    private val cat = Catalogo(
        usuarios = mapOf(1L to Usuario(1, "Carlos", "tecnico1", "x", "TECNICO")),
        vehiculos = mapOf(1L to Vehiculo(1, "AB1234", "Camioneta", TipoVehiculo.EMPRESA, 9.5)),
        centros = mapOf(
            2L to Centro(2, "Hospital Regional", "Servicio de Salud", "C-001"),
            3L to Centro(3, "Clínica Sanatorio", "Clínica Privada", "C-002")
        )
    )

    private fun traslado(uuid: String, destino: Long, estado: String, costo: Double?, ts: Long = 1_000L) = Traslado(
        uuid = uuid, tecnicoId = 1, vehiculoId = 1, origenId = 1, destinoId = destino,
        inicioTs = ts, kmInicio = 0, kmFin = 10, estado = estado, distanciaOficial = 10.0, costoTotal = costo
    )

    @Test
    fun `solo cuenta traslados validados con costo dentro del periodo`() {
        val lista = listOf(
            traslado("a", 2, EstadoTraslado.VALIDADO, 1000.0),
            traslado("b", 3, EstadoTraslado.VALIDADO, 3000.0),
            traslado("c", 2, EstadoTraslado.PENDIENTE, 500.0),
            traslado("d", 2, EstadoTraslado.VALIDADO, null),
            traslado("e", 2, EstadoTraslado.VALIDADO, 900.0, ts = 9_999L)
        )
        val r = ReporteBuilder.construir(lista, cat, desdeTs = 0, hastaTs = 5_000)

        assertEquals(2, r.total.traslados)
        assertEquals(4000.0, r.total.costo, 0.001)
        assertEquals(20.0, r.total.km, 0.001)
        assertEquals("Clínica Privada", r.porCliente.first().clave)
        assertEquals(2, r.porContrato.size)
        assertEquals("Carlos", r.porTecnico.single().clave)
    }

    @Test
    fun `el csv usa punto y coma y trae el total`() {
        val r = ReporteBuilder.construir(listOf(traslado("a", 2, EstadoTraslado.VALIDADO, 1000.0)), cat, 0, 5_000)
        val csv = r.aCsv("2026-06-01", "2026-06-30")
        assertTrue(csv.startsWith("Reporte de costos de traslado;2026-06-01;2026-06-30"))
        assertTrue(csv.contains("Cliente;Servicio de Salud;1;10.0;1000"))
        assertTrue(csv.trimEnd().endsWith("TOTAL;;1;10.0;1000"))
    }
}
