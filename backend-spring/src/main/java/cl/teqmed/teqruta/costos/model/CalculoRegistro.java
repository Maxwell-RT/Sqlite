package cl.teqmed.teqruta.costos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "calculos")
public class CalculoRegistro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String uuid;

    private Double distanciaOficial;
    private Double desviacionPct;
    private boolean desviado;
    private double costoTotal;

    @Column(length = 1000)
    private String detalle;

    @Column(nullable = false)
    private Instant calculadoEn;

    protected CalculoRegistro() {
    }

    public CalculoRegistro(String uuid, Double distanciaOficial, Double desviacionPct, boolean desviado,
                           double costoTotal, String detalle, Instant calculadoEn) {
        this.uuid = uuid;
        this.distanciaOficial = distanciaOficial;
        this.desviacionPct = desviacionPct;
        this.desviado = desviado;
        this.costoTotal = costoTotal;
        this.detalle = detalle;
        this.calculadoEn = calculadoEn;
    }

    public Long getId() { return id; }
    public String getUuid() { return uuid; }
    public Double getDistanciaOficial() { return distanciaOficial; }
    public Double getDesviacionPct() { return desviacionPct; }
    public boolean isDesviado() { return desviado; }
    public double getCostoTotal() { return costoTotal; }
    public String getDetalle() { return detalle; }
    public Instant getCalculadoEn() { return calculadoEn; }
}
