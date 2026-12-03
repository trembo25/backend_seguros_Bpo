package cl.duocuc.seguros.auth.dto;

public record ActualizarPerfilRequest(
        String nombre,
        String correo,
        String foto
) {}
