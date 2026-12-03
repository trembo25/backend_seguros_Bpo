package cl.duocuc.seguros.auth.dto;

public record PerfilResponse(Long id, String nombre, String rut, String correo, String rol, String estado, String foto) {
    public static PerfilResponse de(UsuarioResponse u) {
        return new PerfilResponse(u.id(), u.nombre(), u.rut(), u.correo(), u.rol(), u.estado(), u.foto());
    }
}
