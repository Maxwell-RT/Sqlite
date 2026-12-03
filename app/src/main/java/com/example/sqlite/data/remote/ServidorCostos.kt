package com.example.sqlite.data.remote

import com.example.sqlite.data.Parada
import com.example.sqlite.data.Traslado

data class ResultadoCalculo(
    val distanciaOficial: Double?,
    val desviacionPct: Double?,
    val desviado: Boolean,
    val costo: Double
)

interface ServidorCostos {
    suspend fun prepararLote() {}

    suspend fun procesar(t: Traslado, paradas: List<Parada>): ResultadoCalculo
}
