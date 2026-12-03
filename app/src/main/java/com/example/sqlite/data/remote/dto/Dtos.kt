package com.example.sqlite.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TarifaDto(val id: Long, val tipo: String, val valor: Double, val vigenteDesde: Long, val vigenteHasta: Long?)

data class TramoDto(val origenId: Long, val destinoId: Long, val distanciaKm: Double)

data class VehiculoDto(val id: Long, val tipo: String, val consumoKmPorLitro: Double)

data class CatalogoDto(
    val tarifas: List<TarifaDto>,
    val tramos: List<TramoDto>,
    val vehiculos: List<VehiculoDto>,
    val umbralDesviacionPct: Double
)

data class ParadaDto(val orden: Int, val centroId: Long)

data class TrasladoRequestDto(
    val uuid: String,
    val vehiculoId: Long,
    val origenId: Long,
    val destinoId: Long,
    val kmInicio: Int,
    val kmFin: Int?,
    val peajes: Int,
    val inicioTs: Long,
    val paradas: List<ParadaDto>
)

data class CalculoResponseDto(
    val uuid: String,
    val distanciaOficial: Double?,
    val desviacionPct: Double?,
    val desviado: Boolean,
    val costoTotal: Double,
    val detalle: String?,
    val reprocesado: Boolean
)

data class HealthDto(val estado: String, val servicio: String?, val version: String?)

data class ErrorDto(val error: String?)

data class IndicadorDto(
    val codigo: String?,
    val nombre: String?,
    @SerializedName("unidad_medida") val unidadMedida: String?,
    val fecha: String?,
    val valor: Double
)

data class IndicadoresDto(
    val fecha: String?,
    val uf: IndicadorDto?,
    val dolar: IndicadorDto?,
    val euro: IndicadorDto?,
    val utm: IndicadorDto?
)
