package com.example.sqlite.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class TrasladoConParadas(
    val traslado: Traslado,
    val paradas: List<Parada>
)

data class ResumenSync(
    val pendientes: Int,
    val sincronizados: Int,
    val conError: Int
)

@Dao
interface AppPySyncDao {
    @Query("SELECT * FROM traslados WHERE estado != 'EN_CURSO' AND syncEstado != 'SINCRONIZADO' ORDER BY inicioTs ASC")
    suspend fun obtenerTrasladosPendientes(): List<Traslado>

    @Query("SELECT * FROM paradas WHERE trasladoId = :trasladoId ORDER BY orden ASC")
    suspend fun obtenerParadasDeTraslado(trasladoId: Long): List<Parada>

    @Transaction
    suspend fun obtenerTrasladoConParadas(trasladoId: Long): TrasladoConParadas? {
        val traslado = obtenerTrasladoPorId(trasladoId) ?: return null
        val paradas = obtenerParadasDeTraslado(trasladoId)
        return TrasladoConParadas(traslado, paradas)
    }

    @Query("SELECT * FROM traslados WHERE id = :id LIMIT 1")
    suspend fun obtenerTrasladoPorId(id: Long): Traslado?

    @Query("SELECT * FROM traslados WHERE uuid = :uuid LIMIT 1")
    suspend fun obtenerTrasladoPorUuid(uuid: String): Traslado?

    @Query("SELECT * FROM bitacora ORDER BY id DESC LIMIT :limite")
    suspend fun obtenerBitacoraParaExportar(limite: Int = 100): List<Bitacora>

    @Query("""
        UPDATE traslados
        SET syncEstado = 'SINCRONIZADO',
            syncError = NULL,
            distanciaOficial = :distanciaOficial,
            desviacionPct = :desviacionPct,
            desviado = :desviado,
            costoTotal = :costoTotal
        WHERE uuid = :uuid
    """)
    suspend fun marcarSincronizadoDesdeAppPy(
        uuid: String,
        distanciaOficial: Double?,
        desviacionPct: Double?,
        desviado: Boolean,
        costoTotal: Double?
    )

    @Query("""
        UPDATE traslados
        SET syncEstado = 'ERROR',
            syncError = :mensajeError
        WHERE uuid = :uuid
    """)
    suspend fun registrarErrorDesdeAppPy(
        uuid: String,
        mensajeError: String
    )

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN syncEstado = 'PENDIENTE' THEN 1 ELSE 0 END), 0) AS pendientes,
            COALESCE(SUM(CASE WHEN syncEstado = 'SINCRONIZADO' THEN 1 ELSE 0 END), 0) AS sincronizados,
            COALESCE(SUM(CASE WHEN syncEstado = 'ERROR' THEN 1 ELSE 0 END), 0) AS conError
        FROM traslados
        WHERE estado != 'EN_CURSO'
    """)
    fun observarResumenSync(): Flow<ResumenSync>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTarifaDesdeAppPy(tarifa: Tarifa): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCentroDesdeAppPy(centro: Centro): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTramoDesdeAppPy(tramo: Tramo): Long
}
