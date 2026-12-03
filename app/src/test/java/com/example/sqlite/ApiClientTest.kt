package com.example.sqlite

import com.example.sqlite.data.remote.ApiClient
import com.example.sqlite.data.remote.api.IndicadoresApi
import com.example.sqlite.data.remote.api.TeqRutaApi
import com.example.sqlite.data.remote.dto.CatalogoDto
import com.example.sqlite.data.remote.dto.ParadaDto
import com.example.sqlite.data.remote.dto.TrasladoRequestDto
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class ApiClientTest {
    private lateinit var servidor: MockWebServer

    @Before
    fun iniciar() {
        servidor = MockWebServer()
        servidor.start()
    }

    @After
    fun detener() {
        servidor.shutdown()
    }

    private fun teqRuta() = ApiClient.crear(servidor.url("/").toString(), TeqRutaApi::class.java)

    private val request = TrasladoRequestDto(
        uuid = "abc-123", vehiculoId = 1, origenId = 1, destinoId = 2,
        kmInicio = 1000, kmFin = 1006, peajes = 0, inicioTs = 1_780_000_000_000, paradas = listOf(ParadaDto(1, 3))
    )

    @Test
    fun `envia el traslado y lee el costo calculado por Spring Boot`() = runTest {
        servidor.enqueue(
            MockResponse().setHeader("Content-Type", "application/json").setBody(
                """{"uuid":"abc-123","distanciaOficial":6.0,"desviacionPct":0.0,"desviado":false,
                   "costoTotal":789.47,"detalle":"x","calculadoEn":"2026-06-01T12:00:00Z","reprocesado":false}"""
            )
        )

        val r = teqRuta().calcular(request)

        assertEquals(789.47, r.costoTotal, 0.0)
        assertEquals(6.0, r.distanciaOficial!!, 0.0)
        val enviado = servidor.takeRequest()
        assertEquals("POST", enviado.method)
        assertEquals("/api/traslados/calcular", enviado.path)
        val body = enviado.body.readUtf8()
        assertTrue(body.contains("\"uuid\":\"abc-123\""))
        assertTrue(body.contains("\"paradas\":[{\"orden\":1,\"centroId\":3}]"))
    }

    @Test
    fun `publica el catalogo con PUT`() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(204))
        val r = teqRuta().publicarCatalogo(CatalogoDto(emptyList(), emptyList(), emptyList(), 10.0))
        assertTrue(r.isSuccessful)
        assertEquals("PUT", servidor.takeRequest().method)
    }

    @Test
    fun `muestra el mensaje de error que envia el backend`() = runTest {
        servidor.enqueue(
            MockResponse().setResponseCode(422).setHeader("Content-Type", "application/json")
                .setBody("""{"error":"No hay tarifa COMBUSTIBLE vigente a la fecha del traslado"}""")
        )
        try {
            teqRuta().calcular(request)
            fail("Debía lanzar HttpException")
        } catch (e: Exception) {
            assertEquals("No hay tarifa COMBUSTIBLE vigente a la fecha del traslado", ApiClient.mensajeDeError(e))
        }
    }

    @Test
    fun `sin servidor el mensaje es de conexion`() = runTest {
        val url = servidor.url("/").toString()
        servidor.shutdown()
        try {
            ApiClient.crear(url, TeqRutaApi::class.java).health()
            fail("Debía fallar la conexión")
        } catch (e: Exception) {
            assertEquals("No se pudo conectar con el servidor", ApiClient.mensajeDeError(e))
        }
    }

    @Test
    fun `lee la respuesta de la API externa mindicador`() = runTest {
        servidor.enqueue(
            MockResponse().setHeader("Content-Type", "application/json").setBody(
                """{"version":"1.7.0","autor":"mindicador.cl","fecha":"2026-12-02T03:00:00.000Z",
                   "uf":{"codigo":"uf","nombre":"Unidad de fomento (UF)","unidad_medida":"Pesos","fecha":"2026-12-02T03:00:00.000Z","valor":39500.12},
                   "dolar":{"codigo":"dolar","nombre":"Dólar observado","unidad_medida":"Pesos","fecha":"2026-12-02T03:00:00.000Z","valor":945.3}}"""
            )
        )
        val api = ApiClient.crear(servidor.url("/").toString(), IndicadoresApi::class.java)
        val d = api.indicadores()
        assertEquals(39500.12, d.uf!!.valor, 0.0)
        assertEquals("Pesos", d.uf!!.unidadMedida)
        assertEquals(945.3, d.dolar!!.valor, 0.0)
        assertEquals("/api", servidor.takeRequest().path)
    }
}
