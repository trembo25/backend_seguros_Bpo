package cl.duocuc.seguros.auth.client;

import cl.duocuc.seguros.auth.dto.CrearSiniestroAseguradoRequest;
import cl.duocuc.seguros.auth.dto.SiniestroDetalle;
import cl.duocuc.seguros.auth.dto.SiniestroResumen;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "liquidador-service")
public interface LiquidadorClient {

    @GetMapping("/liquidador/consultas/asegurado/siniestros")
    List<SiniestroResumen> misSiniestros(@RequestHeader("Authorization") String authorization);

    @GetMapping("/liquidador/consultas/asegurado/siniestros/{numero}")
    SiniestroDetalle detalle(@RequestHeader("Authorization") String authorization,
                             @PathVariable("numero") String numero);

    @PostMapping("/liquidador/consultas/asegurado/siniestros")
    SiniestroDetalle crearSiniestro(@RequestHeader("Authorization") String authorization,
                                    @RequestBody CrearSiniestroAseguradoRequest request);
}
