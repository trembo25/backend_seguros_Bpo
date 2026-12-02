package cl.duocuc.seguros.analista.dto;

public record AutorizarAseguradoResponse(
        Long idUsuario,
        String nombre,
        String rut,
        String correo,
        String rol,
        String estado,
        String mensaje
) {}
