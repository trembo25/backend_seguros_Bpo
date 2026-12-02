package cl.duocuc.seguros.analista.dto;

import java.util.Map;

public record MetricasPanel(
        long total,
        long activos,
        long cerrados,
        Map<String, Long> porEstado
) {}
