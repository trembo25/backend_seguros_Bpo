package cl.duocuc.seguros.analista.dto;

public record UsuarioRemoto(
        Long id,
        String nombre,
        String rut,
        String correo,
        String rol,
        String estado
) {}
