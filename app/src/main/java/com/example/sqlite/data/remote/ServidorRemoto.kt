package com.example.sqlite.data.remote

import com.example.sqlite.data.AppDatabase
import com.example.sqlite.data.Param
import com.example.sqlite.data.Parada
import com.example.sqlite.data.Traslado
import com.example.sqlite.data.registrar
import com.example.sqlite.data.remote.api.TeqRutaApi
import com.example.sqlite.data.remote.dto.CatalogoDto
import com.example.sqlite.data.remote.dto.ParadaDto
import com.example.sqlite.data.remote.dto.TarifaDto
import com.example.sqlite.data.remote.dto.TramoDto
import com.example.sqlite.data.remote.dto.TrasladoRequestDto
import com.example.sqlite.data.remote.dto.VehiculoDto
import kotlinx.coroutines.flow.first

class ServidorRemoto(private val db: AppDatabase, private val api: TeqRutaApi) : ServidorCostos {
    override suspend fun prepararLote() {
        val catalogo = CatalogoDto(
            tarifas = db.tarifaDao().todas().first().map { TarifaDto(it.id, it.tipo, it.valor, it.vigenteDesde, it.vigenteHasta) },
            tramos = db.tramoDao().todos().first().map { TramoDto(it.origenId, it.destinoId, it.distanciaKm) },
            vehiculos = db.vehiculoDao().todos().first().map { VehiculoDto(it.id, it.tipo, it.consumoKmPorLitro) },
            umbralDesviacionPct = db.parametroDao().obtener(Param.UMBRAL_DESVIACION)?.toDoubleOrNull() ?: 10.0
        )
        val r = try {
            api.publicarCatalogo(catalogo)
        } catch (e: Exception) {
            throw IllegalStateException(ApiClient.mensajeDeError(e), e)
        }
        check(r.isSuccessful) { "El servidor rechazó el catálogo (HTTP ${r.code()})" }
    }

    override suspend fun procesar(t: Traslado, paradas: List<Parada>): ResultadoCalculo {
        val request = TrasladoRequestDto(
            uuid = t.uuid, vehiculoId = t.vehiculoId, origenId = t.origenId, destinoId = t.destinoId,
            kmInicio = t.kmInicio, kmFin = t.kmFin, peajes = t.peajes, inicioTs = t.inicioTs,
            paradas = paradas.map { ParadaDto(it.orden, it.centroId) }
        )
        val r = try {
            api.calcular(request)
        } catch (e: Exception) {
            throw IllegalStateException(ApiClient.mensajeDeError(e), e)
        }
        db.registrar(
            null, "CALCULO_COSTO",
            "origen=spring-boot; traslado=${t.uuid}; reprocesado=${r.reprocesado}; costo=${r.costoTotal}; ${r.detalle.orEmpty()}"
        )
        return ResultadoCalculo(r.distanciaOficial, r.desviacionPct, r.desviado, r.costoTotal)
    }
}
