package cl.teqmed.teqruta.costos.dto;

import java.time.Instant;

public record CalculoResponse(
        String uuid,
        Double distanciaOficial,
        Double desviacionPct,
        boolean desviado,
        double costoTotal,
        String detalle,
        Instant calculadoEn,
        boolean reprocesado
) {
}
