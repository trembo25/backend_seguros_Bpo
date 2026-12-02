package cl.duocuc.seguros.analista.client;

import cl.duocuc.seguros.analista.dto.AutorizarAseguradoRequest;
import cl.duocuc.seguros.analista.dto.AutorizarAseguradoResponse;
import cl.duocuc.seguros.analista.dto.UsuarioRemoto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/auth/usuarios")
    List<UsuarioRemoto> usuariosPorRol(@RequestHeader("Authorization") String authorization,
                                       @RequestParam("rol") String rol);

    @GetMapping("/auth/usuarios/pendientes")
    List<UsuarioRemoto> usuariosPendientes(@RequestHeader("Authorization") String authorization);

    @PutMapping("/auth/usuarios/{id}/autorizar")
    AutorizarAseguradoResponse autorizarUsuario(@RequestHeader("Authorization") String authorization,
                                                @PathVariable("id") Long id,
                                                @RequestBody AutorizarAseguradoRequest request);
}
