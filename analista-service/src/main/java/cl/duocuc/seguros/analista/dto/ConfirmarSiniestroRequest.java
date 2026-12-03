package cl.duocuc.seguros.analista.dto;

public record ConfirmarSiniestroRequest(
        Boolean aprobado,
        String observacion
) {}
