package cl.duocuc.seguros.auth.service;

import cl.duocuc.seguros.auth.client.LiquidadorClient;
import cl.duocuc.seguros.auth.dto.*;
import cl.duocuc.seguros.auth.exception.ErroresRemotos;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AseguradoService {

    private static final List<String> ESTADOS = List.of(
            "PENDIENTE", "CONFIRMADO", "EN_REVISION", "DOCUMENTACION_PENDIENTE", "EN_LIQUIDACION", "LIQUIDADO", "RECHAZADO");

    private final AuthService authService;
    private final LiquidadorClient liquidador;

    public AseguradoService(AuthService authService, LiquidadorClient liquidador) {
        this.authService = authService;
        this.liquidador = liquidador;
    }

    public PerfilResponse perfil(Long idUsuario) {
        return PerfilResponse.de(authService.buscar(idUsuario));
    }

    public List<SiniestroResumen> misSiniestros(String authorization) {
        try {
            return liquidador.misSiniestros(authorization);
        } catch (FeignException e) {
            throw ErroresRemotos.traducir(e, "liquidador-service");
        }
    }

    public SiniestroDetalle detalle(String authorization, String numero) {
        try {
            return liquidador.detalle(authorization, numero);
        } catch (FeignException e) {
            throw ErroresRemotos.traducir(e, "liquidador-service");
        }
    }

    public SiniestroDetalle crearSiniestro(String authorization, CrearSiniestroAseguradoRequest request) {
        try {
            return liquidador.crearSiniestro(authorization, request);
        } catch (FeignException e) {
            throw ErroresRemotos.traducir(e, "liquidador-service");
        }
    }

    public ResumenAseguradoResponse resumen(Long idUsuario, String authorization) {
        PerfilResponse perfil = perfil(idUsuario);
        List<SiniestroResumen> lista = misSiniestros(authorization);

        Map<String, Long> porEstado = new LinkedHashMap<>();
        ESTADOS.forEach(e -> porEstado.put(e, 0L));
        lista.forEach(s -> porEstado.merge(s.estado(), 1L, Long::sum));

        int pendientes = lista.stream()
                .filter(s -> "DOCUMENTACION_PENDIENTE".equals(s.estado()))
                .mapToInt(s -> (int) detalle(authorization, s.numero()).documentos().stream()
                        .filter(d -> !d.recibido()).count())
                .sum();
        return new ResumenAseguradoResponse(perfil, lista.size(), porEstado, pendientes);
    }
}
