package cl.duocuc.seguros.liquidador.dto;

import cl.duocuc.seguros.liquidador.model.Siniestro;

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
) {
    public static SiniestroDetalle de(Siniestro s) {
        return new SiniestroDetalle(
                s.getNumero(),
                s.getTipo(),
                s.getDescripcion(),
                s.getFechaSiniestro(),
                s.getEstado().name(),
                s.getIdAsegurado(),
                s.getIdLiquidador(),
                s.getDocumentos().stream().map(DocumentoResponse::de).toList()
        );
    }
}
