package cl.duocuc.seguros.auth.dto;

import cl.duocuc.seguros.auth.model.Usuario;

public record AutorizarAseguradoResponse(
        Long idUsuario,
        String nombre,
        String rut,
        String correo,
        String rol,
        String estado,
        String mensaje
) {
    public static AutorizarAseguradoResponse de(Usuario u, String mensaje) {
        return new AutorizarAseguradoResponse(
                u.getId(),
                u.getNombre(),
                u.getRut(),
                u.getCorreo(),
                u.getRol().getNombre(),
                u.getEstado(),
                mensaje
        );
    }
}
