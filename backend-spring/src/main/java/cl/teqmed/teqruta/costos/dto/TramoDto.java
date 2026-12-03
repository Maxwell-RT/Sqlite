package cl.teqmed.teqruta.costos.dto;

import jakarta.validation.constraints.Positive;

public record TramoDto(long origenId, long destinoId, @Positive double distanciaKm) {
}
