package cl.duocuc.seguros.auth.dto;

import java.time.LocalDate;
import java.util.List;

public record SiniestroDetalle(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador,
        List<DocumentoResponse> documentos
) {}
