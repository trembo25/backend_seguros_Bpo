package cl.duocuc.seguros.analista.controller;

import cl.duocuc.seguros.analista.dto.*;
import cl.duocuc.seguros.analista.security.TokenService;
import cl.duocuc.seguros.analista.service.AnalistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Analista", description = "Panel, filtro de siniestros, liquidadores y autorizacion de asegurados (solo ANALISTA)")
@RestController
@RequestMapping("/analista")
public class AnalistaController {

    private final AnalistaService servicio;
    private final TokenService tokens;

    public AnalistaController(AnalistaService servicio, TokenService tokens) {
        this.servicio = servicio;
        this.tokens = tokens;
    }

    @Operation(summary = "Panel del analista")
    @GetMapping("/panel")
    public PanelResponse panel(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                               @RequestParam(required = false, defaultValue = "TODOS") String estado) {
        tokens.exigirAnalista(auth);
        return servicio.panel(auth, estado);
    }

    @Operation(summary = "Listar siniestros, con filtro opcional por estado")
    @GetMapping("/siniestros")
    public List<SiniestroAnalista> siniestros(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                              @RequestParam(required = false, defaultValue = "TODOS") String estado) {
        tokens.exigirAnalista(auth);
        return servicio.siniestros(auth, estado);
    }

    @Operation(summary = "Detalle de un siniestro")
    @GetMapping("/siniestros/{numero}")
    public SiniestroDetalleRemoto detalle(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                          @PathVariable String numero) {
        tokens.exigirAnalista(auth);
        return servicio.detalle(auth, numero);
    }

    @Operation(summary = "Liquidadores con su carga de trabajo")
    @GetMapping("/liquidadores")
    public List<LiquidadorResumen> liquidadores(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        tokens.exigirAnalista(auth);
        return servicio.liquidadores(auth);
    }

    @Operation(summary = "Confirmar datos de un siniestro reportado antes de asignarlo")
    @PutMapping("/siniestros/{numero}/confirmar")
    public SiniestroAnalista confirmar(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                       @PathVariable String numero,
                                       @RequestBody(required = false) ConfirmarSiniestroRequest r) {
        tokens.exigirAnalista(auth);
        return servicio.confirmar(auth, numero, r);
    }

    @Operation(summary = "Asignar el siniestro a otro liquidador")
    @PutMapping("/siniestros/{numero}/asignar")
    public SiniestroAnalista asignar(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                     @PathVariable String numero,
                                     @Valid @RequestBody AsignarRequest r) {
        tokens.exigirAnalista(auth);
        return servicio.asignar(auth, numero, r.idLiquidador());
    }

    @Operation(summary = "Listar asegurados pendientes de autorizacion")
    @GetMapping("/usuarios/pendientes")
    public List<UsuarioRemoto> usuariosPendientes(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth) {
        tokens.exigirAnalista(auth);
        return servicio.usuariosPendientes(auth);
    }

    @Operation(summary = "Autorizar o rechazar cuenta de un asegurado registrado")
    @PutMapping("/usuarios/{id}/autorizar")
    public AutorizarAseguradoResponse autorizarUsuario(@Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String auth,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody AutorizarAseguradoRequest request) {
        tokens.exigirAnalista(auth);
        return servicio.autorizarUsuario(auth, id, request);
    }
}
