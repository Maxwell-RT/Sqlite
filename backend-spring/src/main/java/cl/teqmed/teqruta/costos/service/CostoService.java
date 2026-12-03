package cl.teqmed.teqruta.costos.service;

import cl.teqmed.teqruta.costos.dto.CalculoResponse;
import cl.teqmed.teqruta.costos.dto.ParadaDto;
import cl.teqmed.teqruta.costos.dto.TarifaDto;
import cl.teqmed.teqruta.costos.dto.TrasladoRequest;
import cl.teqmed.teqruta.costos.dto.VehiculoDto;
import cl.teqmed.teqruta.costos.exception.CalculoException;
import cl.teqmed.teqruta.costos.exception.NoEncontradoException;
import cl.teqmed.teqruta.costos.model.CalculoRegistro;
import cl.teqmed.teqruta.costos.repository.CalculoRegistroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CostoService {
    private static final Logger log = LoggerFactory.getLogger(CostoService.class);

    private final CatalogoService catalogo;
    private final CalculoRegistroRepository repo;

    public CostoService(CatalogoService catalogo, CalculoRegistroRepository repo) {
        this.catalogo = catalogo;
        this.repo = repo;
    }

    @Transactional
    public CalculoResponse calcular(TrasladoRequest r) {
        var existente = repo.findByUuid(r.uuid());
        if (existente.isPresent()) return aRespuesta(existente.get(), true);

        if (r.kmFin() < r.kmInicio()) {
            throw new CalculoException("El kilometraje final no puede ser menor al inicial");
        }
        VehiculoDto vehiculo = catalogo.vehiculo(r.vehiculoId())
                .orElseThrow(() -> new CalculoException("El vehículo " + r.vehiculoId() + " no existe en el servidor"));

        List<Long> cadena = new ArrayList<>();
        cadena.add(r.origenId());
        if (r.paradas() != null) {
            r.paradas().stream().sorted(Comparator.comparingInt(ParadaDto::orden)).forEach(p -> cadena.add(p.centroId()));
        }
        cadena.add(r.destinoId());
        Double oficial = CalculadoraCostos.distanciaOficial(cadena, catalogo::distanciaTramo);

        double declarada = r.kmFin() - r.kmInicio();
        double umbral = catalogo.umbral();
        Double desviacion = CalculadoraCostos.desviacionPct(declarada, oficial);
        boolean desviado = desviacion != null && desviacion > umbral;

        String tipoTarifa = CalculadoraCostos.EMPRESA.equals(vehiculo.tipo()) ? "COMBUSTIBLE" : "KM_PARTICULAR";
        TarifaDto tarifa = catalogo.tarifaVigente(tipoTarifa, r.inicioTs())
                .orElseThrow(() -> new CalculoException("No hay tarifa " + tipoTarifa + " vigente a la fecha del traslado"));

        double distanciaCosto = oficial != null ? oficial : declarada;
        double costo = CalculadoraCostos.costo(distanciaCosto, vehiculo.tipo(), vehiculo.consumoKmPorLitro(),
                tarifa.valor(), r.peajes());

        String detalle = "distancia_costo=" + distanciaCosto + "; declarada=" + declarada + "; oficial=" + oficial
                + "; desviacion_pct=" + desviacion + "; umbral=" + umbral + "; tarifa#" + tarifa.id() + "="
                + tarifa.valor() + "; vehiculo=" + vehiculo.tipo() + "@" + vehiculo.consumoKmPorLitro()
                + "km/L; peajes=" + r.peajes();

        CalculoRegistro guardado = repo.save(new CalculoRegistro(
                r.uuid(), oficial,
                desviacion == null ? null : CalculadoraCostos.redondear2(desviacion),
                desviado, CalculadoraCostos.redondear2(costo), detalle, Instant.now()));
        log.info("Traslado {} calculado: costo={} desviado={}", r.uuid(), guardado.getCostoTotal(), desviado);
        return aRespuesta(guardado, false);
    }

    @Transactional(readOnly = true)
    public CalculoResponse buscar(String uuid) {
        return repo.findByUuid(uuid).map(c -> aRespuesta(c, true))
                .orElseThrow(() -> new NoEncontradoException("No existe un cálculo para el traslado " + uuid));
    }

    @Transactional(readOnly = true)
    public List<CalculoResponse> listar() {
        return repo.findAll().stream().map(c -> aRespuesta(c, true)).toList();
    }

    private static CalculoResponse aRespuesta(CalculoRegistro c, boolean reprocesado) {
        return new CalculoResponse(c.getUuid(), c.getDistanciaOficial(), c.getDesviacionPct(), c.isDesviado(),
                c.getCostoTotal(), c.getDetalle(), c.getCalculadoEn(), reprocesado);
    }
}
