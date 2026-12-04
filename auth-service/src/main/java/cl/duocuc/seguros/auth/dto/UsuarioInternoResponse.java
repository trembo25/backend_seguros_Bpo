package cl.duocuc.seguros.auth.dto;

import cl.duocuc.seguros.auth.model.Usuario;

public record UsuarioInternoResponse(
        Long id,
        String nombre,
        String rut,
        String correo,
        String correoPersonal,
        String rol,
        String estado,
        String mensaje
) {
    public static UsuarioInternoResponse de(Usuario u, String correoPersonal) {
        return new UsuarioInternoResponse(
                u.getId(),
                u.getNombre(),
                u.getRut(),
                u.getCorreo(),
                correoPersonal,
                u.getRol().getNombre(),
                u.getEstado(),
                "Usuario interno creado y credenciales enviadas a " + correoPersonal
        );
    }
}
