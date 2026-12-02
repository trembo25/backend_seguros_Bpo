package cl.duocuc.seguros.liquidador.dto;

import cl.duocuc.seguros.liquidador.model.Siniestro;

import java.time.LocalDate;

public record SiniestroAnalista(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador
) {
    public static SiniestroAnalista de(Siniestro s) {
        return new SiniestroAnalista(s.getNumero(), s.getTipo(), s.getDescripcion(),
                s.getFechaSiniestro(), s.getEstado().name(), s.getIdAsegurado(), s.getIdLiquidador());
    }
}
