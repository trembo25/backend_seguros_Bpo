package cl.duocuc.seguros.analista.dto;

import java.time.LocalDate;

public record SiniestroAnalista(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador,
        String nombreLiquidador
) {
    public static SiniestroAnalista de(SiniestroRemoto s, String nombreLiquidador) {
        return new SiniestroAnalista(
                s.numero(),
                s.tipo(),
                s.descripcion(),
                s.fechaSiniestro(),
                s.estado(),
                s.idAsegurado(),
                s.idLiquidador(),
                nombreLiquidador
        );
    }
}
