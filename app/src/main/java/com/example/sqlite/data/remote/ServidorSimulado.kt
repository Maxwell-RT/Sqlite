package com.example.sqlite.data.remote

import com.example.sqlite.data.AppDatabase
import com.example.sqlite.data.Param
import com.example.sqlite.data.Parada
import com.example.sqlite.data.TipoTarifa
import com.example.sqlite.data.TipoVehiculo
import com.example.sqlite.data.Traslado
import com.example.sqlite.data.registrar
import com.example.sqlite.util.CalculadoraCostos
import com.example.sqlite.util.Fmt

class ServidorSimulado(private val db: AppDatabase) : ServidorCostos {
    override suspend fun procesar(t: Traslado, paradas: List<Parada>): ResultadoCalculo {
        val kmFin = t.kmFin ?: error("El traslado no tiene kilometraje final")
        val declarada = (kmFin - t.kmInicio).toDouble()
        val vehiculo = db.vehiculoDao().porId(t.vehiculoId) ?: error("El vehículo del traslado no existe")

        val cadena = CalculadoraCostos.cadena(t.origenId, paradas.sortedBy { it.orden }.map { it.centroId }, t.destinoId)
        val distOficial = CalculadoraCostos.distanciaOficial(cadena) { a, b -> db.tramoDao().entre(a, b)?.distanciaKm }

        val umbral = db.parametroDao().obtener(Param.UMBRAL_DESVIACION)?.toDoubleOrNull() ?: 10.0
        val desviacion = CalculadoraCostos.desviacionPct(declarada, distOficial)
        val desviado = desviacion != null && desviacion > umbral

        val tipoTarifa = if (vehiculo.tipo == TipoVehiculo.EMPRESA) TipoTarifa.COMBUSTIBLE else TipoTarifa.KM_PARTICULAR
        val tarifa = db.tarifaDao().vigenteEn(tipoTarifa, t.inicioTs)
            ?: error("No hay tarifa ${TipoTarifa.etiqueta(tipoTarifa)} vigente al ${Fmt.fecha(t.inicioTs)}")
        val distanciaCosto = distOficial ?: declarada
        val costo = CalculadoraCostos.costo(distanciaCosto, vehiculo.tipo, vehiculo.consumoKmPorLitro, tarifa.valor, t.peajes)

        db.registrar(
            null, "CALCULO_COSTO",
            "origen=simulado; traslado=${t.uuid}; distancia_costo=$distanciaCosto; distancia_declarada=$declarada; " +
                "distancia_oficial=$distOficial; desviacion_pct=$desviacion; umbral=$umbral; " +
                "tarifa#${tarifa.id}=${tarifa.valor}; consumo=${vehiculo.consumoKmPorLitro}km/L; peajes=${t.peajes}; costo=$costo"
        )
        return ResultadoCalculo(distOficial, desviacion, desviado, costo)
    }
}
