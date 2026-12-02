package cl.duocuc.seguros.analista.dto;

import jakarta.validation.constraints.NotNull;

public record AutorizarAseguradoRequest(
        @NotNull(message = "Debe indicar si el asegurado es aprobado o rechazado") Boolean aprobado,
        String observacion
) {}
