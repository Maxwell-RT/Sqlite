package cl.teqmed.teqruta.costos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TarifaDto(
        @NotNull Long id,
        @NotBlank String tipo,
        @Positive double valor,
        long vigenteDesde,
        Long vigenteHasta
) {
    public boolean vigenteEn(long ts) {
        return ts >= vigenteDesde && (vigenteHasta == null || ts <= vigenteHasta);
    }
}
