package cl.duocuc.seguros.auth.dto;

import java.time.LocalDate;

public record SiniestroResumen(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador
) {}
