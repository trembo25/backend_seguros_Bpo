package cl.duocuc.seguros.auth.controller;

import cl.duocuc.seguros.auth.dto.*;
import cl.duocuc.seguros.auth.exception.ApiException;
import cl.duocuc.seguros.auth.service.AuthService;
import cl.duocuc.seguros.auth.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Usuarios y Administracion", description = "Gestion de usuarios internos por ADMIN y autorizacion de asegurados por ANALISTA")
@RestController
@RequestMapping("/auth/usuarios")
public class UsuarioController {

    private final AuthService auth;
    private final JwtService jwt;

    public UsuarioController(AuthService auth, JwtService jwt) {
        this.auth = auth;
        this.jwt = jwt;
    }

    @Operation(summary = "Crear usuario interno ANALISTA o LIQUIDADOR (solo ADMIN)")
    @ApiResponse(responseCode = "201", description = "Usuario interno creado con correo corporativo y clave temporal")
    @ApiResponse(responseCode = "403", description = "Solo el ADMIN puede crear usuarios internos")
    @PostMapping("/interno")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioInternoResponse crearInterno(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization,
                                               @Valid @RequestBody CrearUsuarioInternoRequest request) {
        if (!"ADMIN".equals(jwt.rolDesdeHeader(authorization))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo el administrador puede crear usuarios internos");
        }
        return auth.crearUsuarioInterno(request);
    }

    @Operation(summary = "Buscar usuario por id")
    @GetMapping("/{id}")
    public UsuarioResponse porId(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization,
                                 @PathVariable Long id) {
        Long idToken = jwt.idDesdeHeader(authorization);
        String rol = jwt.rolDesdeHeader(authorization);
        if (!"LIQUIDADOR".equals(rol) && !"ANALISTA".equals(rol) && !"ADMIN".equals(rol) && !idToken.equals(id)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para ver a otro usuario");
        }
        return auth.buscar(id);
    }

    @Operation(summary = "Listar usuarios por rol")
    @GetMapping
    public List<UsuarioResponse> porRol(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization,
                                        @RequestParam String rol) {
        String rolToken = jwt.rolDesdeHeader(authorization);
        if (!"ANALISTA".equals(rolToken) && !"ADMIN".equals(rolToken)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo un analista o administrador puede listar usuarios");
        }
        return auth.listarPorRol(rol);
    }

    @Operation(summary = "Listar asegurados pendientes de autorizacion (solo ANALISTA)")
    @GetMapping("/pendientes")
    public List<UsuarioResponse> pendientes(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (!"ANALISTA".equals(jwt.rolDesdeHeader(authorization))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo un analista puede ver pendientes");
        }
        return auth.listarPendientes();
    }

    @Operation(summary = "Autorizar o rechazar cuenta de asegurado (solo ANALISTA)")
    @PutMapping("/{id}/autorizar")
    public AutorizarAseguradoResponse autorizar(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorization,
                                                @PathVariable Long id,
                                                @Valid @RequestBody AutorizarAseguradoRequest request) {
        if (!"ANALISTA".equals(jwt.rolDesdeHeader(authorization))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo un analista puede autorizar usuarios");
        }
        return auth.autorizarAsegurado(id, request);
    }
}
