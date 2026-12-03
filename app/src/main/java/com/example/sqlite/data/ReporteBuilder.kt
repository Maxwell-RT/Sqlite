package com.example.sqlite.data

object ReporteBuilder {
    fun construir(traslados: List<Traslado>, cat: Catalogo, desdeTs: Long, hastaTs: Long): Reporte {
        val validos = traslados.filter {
            it.estado == EstadoTraslado.VALIDADO && it.costoTotal != null && it.inicioTs in desdeTs..hastaTs
        }

        fun km(t: Traslado) = t.distanciaOficial ?: ((t.kmFin ?: t.kmInicio) - t.kmInicio).toDouble()

        fun agrupar(clave: (Traslado) -> String): List<FilaReporte> =
            validos.groupBy(clave).map { (k, lista) ->
                FilaReporte(k, lista.size, lista.sumOf { km(it) }, lista.sumOf { it.costoTotal ?: 0.0 })
            }.sortedByDescending { it.costo }

        return Reporte(
            total = FilaReporte("Total", validos.size, validos.sumOf { km(it) }, validos.sumOf { it.costoTotal ?: 0.0 }),
            porCliente = agrupar { cat.cliente(it.destinoId) },
            porContrato = agrupar { cat.contrato(it.destinoId) },
            porTecnico = agrupar { cat.usuario(it.tecnicoId) },
            porVehiculo = agrupar { cat.vehiculo(it.vehiculoId) }
        )
    }
}
