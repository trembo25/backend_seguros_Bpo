package cl.duocuc.seguros.auth.dto;

import java.util.Map;

public record ResumenAseguradoResponse(
        PerfilResponse perfil,
        int totalSiniestros,
        Map<String, Long> porEstado,
        int documentosPendientes
) {}
