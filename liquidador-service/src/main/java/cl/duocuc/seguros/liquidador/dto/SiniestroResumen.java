package cl.duocuc.seguros.liquidador.dto;

import cl.duocuc.seguros.liquidador.model.Siniestro;

import java.time.LocalDate;

public record SiniestroResumen(
        String numero,
        String tipo,
        String descripcion,
        LocalDate fechaSiniestro,
        String estado,
        Long idAsegurado,
        Long idLiquidador
) {
    public static SiniestroResumen de(Siniestro s) {
        return new SiniestroResumen(s.getNumero(), s.getTipo(), s.getDescripcion(),
                s.getFechaSiniestro(), s.getEstado().name(), s.getIdAsegurado(), s.getIdLiquidador());
    }
}
