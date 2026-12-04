package cl.duocuc.seguros.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CrearUsuarioInternoRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El apellido es obligatorio") String apellido,
        @NotBlank(message = "El RUT es obligatorio") String rut,
        @NotBlank(message = "El rol es obligatorio") String rol,
        @NotBlank(message = "El correo personal es obligatorio")
        @Email(message = "El correo personal no es válido") String correoPersonal
) {}
