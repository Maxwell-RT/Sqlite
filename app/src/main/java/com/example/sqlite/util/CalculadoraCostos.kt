package com.example.sqlite.util

import com.example.sqlite.data.TipoVehiculo
import kotlin.math.abs
import kotlin.math.roundToLong

object CalculadoraCostos {
    fun cadena(origenId: Long, paradasEnOrden: List<Long>, destinoId: Long): List<Long> =
        listOf(origenId) + paradasEnOrden + destinoId

    inline fun distanciaOficial(cadena: List<Long>, tramo: (Long, Long) -> Double?): Double? {
        var total = 0.0
        for ((a, b) in cadena.zipWithNext()) {
            if (a == b) continue
            total += tramo(a, b) ?: return null
        }
        return total
    }

    fun desviacionPct(declarada: Double, oficial: Double?): Double? =
        if (oficial == null || oficial <= 0) null else abs(declarada - oficial) / oficial * 100

    fun costo(distanciaKm: Double, tipoVehiculo: String, consumoKmPorLitro: Double, valorTarifa: Double, peajes: Int): Double {
        val base = if (tipoVehiculo == TipoVehiculo.EMPRESA) distanciaKm / consumoKmPorLitro * valorTarifa
        else distanciaKm * valorTarifa
        return base + peajes
    }

    fun redondear2(v: Double): Double = (v * 100).roundToLong() / 100.0
}
