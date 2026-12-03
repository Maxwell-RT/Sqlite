package cl.teqmed.teqruta.costos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record TrasladoRequest(
        @NotBlank(message = "El uuid del traslado es obligatorio") String uuid,
        @NotNull Long vehiculoId,
        @NotNull Long origenId,
        @NotNull Long destinoId,
        @NotNull @PositiveOrZero Integer kmInicio,
        @NotNull(message = "El traslado no tiene kilometraje final") @PositiveOrZero Integer kmFin,
        @PositiveOrZero int peajes,
        @NotNull Long inicioTs,
        List<@Valid ParadaDto> paradas
) {
}
