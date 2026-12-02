package cl.duocuc.seguros.analista.dto;

import java.time.LocalDate;

public record SiniestroRemoto(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador
) {}
