package cl.duocuc.seguros.liquidador.dto;

public record ConfirmarSiniestroRequest(
        Boolean aprobado,
        String observacion
) {}
