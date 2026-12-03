package cl.teqmed.teqruta.costos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CatalogoDto(
        @NotNull List<@Valid TarifaDto> tarifas,
        @NotNull List<@Valid TramoDto> tramos,
        @NotNull List<@Valid VehiculoDto> vehiculos,
        @Positive double umbralDesviacionPct
) {
}
