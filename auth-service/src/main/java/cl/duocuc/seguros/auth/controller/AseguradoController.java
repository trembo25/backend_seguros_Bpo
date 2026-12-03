package cl.duocuc.seguros.auth.controller;

import cl.duocuc.seguros.auth.dto.*;
import cl.duocuc.seguros.auth.exception.ApiException;
import cl.duocuc.seguros.auth.service.AseguradoService;
import cl.duocuc.seguros.auth.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Asegurado", description = "Perfil y siniestros del asegurado autenticado (solo ASEGURADO)")
@RestController
@RequestMapping("/asegurado")
public class AseguradoController {

    private final AseguradoService servicio;
    private final JwtService jwt;

    public AseguradoController(AseguradoService servicio, JwtService jwt) {
        this.servicio = servicio;
        this.jwt = jwt;
    }

    private Long exigirAsegurado(String auth) {
        Long id = jwt.idDesdeHeader(auth);
        String rol = jwt.rolDesdeHeader(auth);
        if (!"ASEGURADO".equals(rol)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo un asegurado puede realizar esta acción");
        }
        return id;
    }

    @Operation(summary = "Mi perfil")
    @GetMapping("/perfil")
    public PerfilResponse perfil(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        return servicio.perfil(exigirAsegurado(auth));
    }

    @Operation(summary = "Resumen para la pantalla de inicio")
    @GetMapping("/resumen")
    public ResumenAseguradoResponse resumen(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        return servicio.resumen(exigirAsegurado(auth), auth);
    }

    @Operation(summary = "Mis siniestros")
    @GetMapping("/siniestros")
    public List<SiniestroResumen> siniestros(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        exigirAsegurado(auth);
        return servicio.misSiniestros(auth);
    }

    @Operation(summary = "Reportar nuevo siniestro (queda en estado PENDIENTE)")
    @PostMapping("/siniestros")
    @ResponseStatus(HttpStatus.CREATED)
    public SiniestroDetalle crearSiniestro(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                           @Valid @RequestBody CrearSiniestroAseguradoRequest request) {
        exigirAsegurado(auth);
        return servicio.crearSiniestro(auth, request);
    }

    @Operation(summary = "Detalle de uno de mis siniestros")
    @GetMapping("/siniestros/{numero}")
    public SiniestroDetalle detalle(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                    @PathVariable String numero) {
        exigirAsegurado(auth);
        return servicio.detalle(auth, numero);
    }
}
