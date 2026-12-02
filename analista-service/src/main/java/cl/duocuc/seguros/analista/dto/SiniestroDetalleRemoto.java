package cl.duocuc.seguros.analista.dto;

import java.time.LocalDate;
import java.util.List;

public record SiniestroDetalleRemoto(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador,
        List<DocumentoRemoto> documentos
) {}
