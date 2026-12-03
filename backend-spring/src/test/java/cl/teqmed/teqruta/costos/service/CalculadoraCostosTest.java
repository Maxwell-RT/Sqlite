package cl.teqmed.teqruta.costos.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CalculadoraCostosTest {
    private final Map<String, Double> tramos = Map.of("1-2", 6.0, "2-3", 3.0, "1-3", 5.0);
    private final BiFunction<Long, Long, Double> tramo = (a, b) -> {
        Double d = tramos.get(a + "-" + b);
        return d != null ? d : tramos.get(b + "-" + a);
    };

    @Test
    void sumaTramosDeOrigenAParadasYDestino() {
        assertEquals(9.0, CalculadoraCostos.distanciaOficial(List.of(1L, 2L, 3L), tramo));
    }

    @Test
    void ignoraTramosHaciaElMismoCentro() {
        assertEquals(6.0, CalculadoraCostos.distanciaOficial(List.of(1L, 1L, 2L), tramo));
    }

    @Test
    void devuelveNullSiFaltaUnTramo() {
        assertNull(CalculadoraCostos.distanciaOficial(List.of(1L, 9L), tramo));
    }

    @Test
    void desviacionPorcentual() {
        assertEquals(50.0, CalculadoraCostos.desviacionPct(15, 10.0), 0.0001);
        assertNull(CalculadoraCostos.desviacionPct(15, null));
    }

    @Test
    void costoVehiculoEmpresaUsaConsumoYPrecioLitro() {
        assertEquals(2800.0, CalculadoraCostos.costo(19, "EMPRESA", 9.5, 1250, 300), 0.0001);
    }

    @Test
    void costoVehiculoParticularUsaValorPorKm() {
        assertEquals(5460.0, CalculadoraCostos.costo(18, "PARTICULAR", 12, 220, 1500), 0.0001);
    }
}
