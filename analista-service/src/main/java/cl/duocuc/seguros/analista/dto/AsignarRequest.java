package cl.duocuc.seguros.analista.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarRequest(
        @NotNull(message = "El idLiquidador es obligatorio") Long idLiquidador
) {}
