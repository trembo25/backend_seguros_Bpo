package cl.duocuc.seguros.auth.dto;

import cl.duocuc.seguros.auth.model.Usuario;

public record UsuarioInternoResponse(
        Long id,
        String nombre,
        String rut,
        String correo,
        String rol,
        String estado,
        String claveTemporal,
        String mensaje
) {
    public static UsuarioInternoResponse de(Usuario u, String claveTemporal) {
        return new UsuarioInternoResponse(
                u.getId(),
                u.getNombre(),
                u.getRut(),
                u.getCorreo(),
                u.getRol().getNombre(),
                u.getEstado(),
                claveTemporal,
                "Usuario interno creado correctamente"
        );
    }
}
