package cl.duocuc.seguros.analista.dto;

public record LiquidadorResumen(
        Long id,
        String nombre,
        String correo,
        long siniestrosActivos,
        long siniestrosTotales
) {}
