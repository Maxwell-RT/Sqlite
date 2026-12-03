package cl.teqmed.teqruta.costos.service;

import cl.teqmed.teqruta.costos.dto.CatalogoDto;
import cl.teqmed.teqruta.costos.dto.TarifaDto;
import cl.teqmed.teqruta.costos.dto.TramoDto;
import cl.teqmed.teqruta.costos.dto.VehiculoDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class CatalogoService {
    private volatile CatalogoDto actual = inicial();

    public CatalogoDto obtener() {
        return actual;
    }

    public void reemplazar(CatalogoDto nuevo) {
        actual = nuevo;
    }

    public Optional<VehiculoDto> vehiculo(long id) {
        return actual.vehiculos().stream().filter(v -> v.id() == id).findFirst();
    }

    public Double distanciaTramo(long a, long b) {
        return actual.tramos().stream()
                .filter(t -> (t.origenId() == a && t.destinoId() == b) || (t.origenId() == b && t.destinoId() == a))
                .map(TramoDto::distanciaKm)
                .findFirst()
                .orElse(null);
    }

    public Optional<TarifaDto> tarifaVigente(String tipo, long ts) {
        return actual.tarifas().stream()
                .filter(t -> t.tipo().equals(tipo) && t.vigenteEn(ts))
                .max(Comparator.comparingLong(TarifaDto::vigenteDesde));
    }

    public double umbral() {
        return actual.umbralDesviacionPct();
    }

    private static CatalogoDto inicial() {
        long desde = LocalDate.of(2026, 1, 1).atStartOfDay(ZoneId.of("America/Santiago")).toInstant().toEpochMilli();
        return new CatalogoDto(
                List.of(
                        new TarifaDto(1L, "COMBUSTIBLE", 1250.0, desde, null),
                        new TarifaDto(2L, "KM_PARTICULAR", 220.0, desde, null)
                ),
                List.of(
                        new TramoDto(1, 2, 6.0),
                        new TramoDto(1, 3, 5.0),
                        new TramoDto(2, 3, 3.0),
                        new TramoDto(1, 4, 18.0),
                        new TramoDto(2, 4, 17.0),
                        new TramoDto(1, 5, 32.0)
                ),
                List.of(
                        new VehiculoDto(1, "EMPRESA", 9.5),
                        new VehiculoDto(2, "PARTICULAR", 12.0)
                ),
                10.0
        );
    }
}
