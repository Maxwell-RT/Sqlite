package cl.teqmed.teqruta.costos.service;

import java.util.List;
import java.util.function.BiFunction;

public final class CalculadoraCostos {
    public static final String EMPRESA = "EMPRESA";

    private CalculadoraCostos() {
    }

    public static Double distanciaOficial(List<Long> cadena, BiFunction<Long, Long, Double> tramo) {
        double total = 0;
        for (int i = 0; i < cadena.size() - 1; i++) {
            Long a = cadena.get(i);
            Long b = cadena.get(i + 1);
            if (a.equals(b)) continue;
            Double km = tramo.apply(a, b);
            if (km == null) return null;
            total += km;
        }
        return total;
    }

    public static Double desviacionPct(double declarada, Double oficial) {
        if (oficial == null || oficial <= 0) return null;
        return Math.abs(declarada - oficial) / oficial * 100.0;
    }

    public static double costo(double distanciaKm, String tipoVehiculo, double consumoKmPorLitro,
                               double valorTarifa, int peajes) {
        double base = EMPRESA.equals(tipoVehiculo)
                ? distanciaKm / consumoKmPorLitro * valorTarifa
                : distanciaKm * valorTarifa;
        return base + peajes;
    }

    public static double redondear2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
