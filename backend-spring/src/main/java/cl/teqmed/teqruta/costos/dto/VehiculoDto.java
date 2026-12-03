package cl.teqmed.teqruta.costos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record VehiculoDto(long id, @NotBlank String tipo, @Positive double consumoKmPorLitro) {
}
