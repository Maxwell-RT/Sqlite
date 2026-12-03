package com.example.sqlite

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sqlite.data.AppDatabase
import com.example.sqlite.data.DemoData
import com.example.sqlite.data.EstadoSync
import com.example.sqlite.data.EstadoTraslado
import com.example.sqlite.data.Parada
import com.example.sqlite.data.Traslado
import com.example.sqlite.data.TrasladoRepository
import com.example.sqlite.data.remote.ResultadoCalculo
import com.example.sqlite.data.remote.ServidorCostos
import com.example.sqlite.data.remote.ServidorSimulado
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrasladoFlujoTest {
    private lateinit var db: AppDatabase

    @Before
    fun crear() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase::class.java).build()
        DemoData.cargar(db)
    }

    @After
    fun cerrar() = db.close()

    private suspend fun tecnico1() = db.usuarioDao().porUsername("tecnico1")!!

    @Test
    fun iniciarFinalizarYSincronizarConServidorSimulado() = runBlocking {
        val repo = TrasladoRepository(db, ServidorSimulado(db))
        val t = tecnico1()

        repo.iniciar(t.id, vehiculoId = 1, origenId = 1, destinoId = 2, visitaId = null, kmInicio = 1000, ubicacion = null)
        val activo = repo.activo(t.id).first()
        assertNotNull(activo)
        repo.finalizar(activo!!.id, kmFin = 1006, peajesUltimoTramo = 0, ubicacion = null)

        assertEquals(1, repo.sincronizarPendientes())
        val guardado = db.trasladoDao().porId(activo.id)!!
        assertEquals(EstadoTraslado.PENDIENTE, guardado.estado)
        assertEquals(EstadoSync.SINCRONIZADO, guardado.syncEstado)
        assertEquals(6.0, guardado.distanciaOficial!!, 0.001)
        assertEquals(6.0 / 9.5 * 1250, guardado.costoTotal!!, 0.01)
    }

    @Test
    fun sinConexionElTrasladoQuedaConErrorYSeReintenta() = runBlocking {
        val caido = object : ServidorCostos {
            override suspend fun prepararLote() {
                throw IllegalStateException("No se pudo conectar con el servidor")
            }
            override suspend fun procesar(t: Traslado, paradas: List<Parada>) = ResultadoCalculo(null, null, false, 0.0)
        }
        val t = tecnico1()
        val repo = TrasladoRepository(db, caido)
        repo.iniciar(t.id, 1, 1, 2, null, 500, null)
        val id = repo.activo(t.id).first()!!.id
        repo.finalizar(id, 506, 0, null)

        assertEquals(0, repo.sincronizarPendientes())
        val conError = db.trasladoDao().porId(id)!!
        assertEquals(EstadoSync.ERROR, conError.syncEstado)
        assertEquals("No se pudo conectar con el servidor", conError.syncError)

        assertEquals(1, TrasladoRepository(db, ServidorSimulado(db)).sincronizarPendientes())
        assertEquals(EstadoSync.SINCRONIZADO, db.trasladoDao().porId(id)!!.syncEstado)
    }

    @Test
    fun noPermiteKilometrajeFinalMenorAlInicial() = runBlocking {
        val repo = TrasladoRepository(db, ServidorSimulado(db))
        val t = tecnico1()
        repo.iniciar(t.id, 1, 1, 2, null, 1000, null)
        val id = repo.activo(t.id).first()!!.id
        val error = runCatching { repo.finalizar(id, 900, 0, null) }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }
}
