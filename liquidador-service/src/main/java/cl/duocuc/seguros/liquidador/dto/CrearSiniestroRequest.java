package cl.duocuc.seguros.liquidador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CrearSiniestroRequest(
        @NotNull(message = "El idAsegurado es obligatorio") Long idAsegurado,
        @NotBlank(message = "El tipo es obligatorio") String tipo,
        @NotBlank(message = "La descripción es obligatoria") String descripcion,
        @NotNull(message = "La fechaSiniestro es obligatoria") LocalDate fechaSiniestro
) {}
