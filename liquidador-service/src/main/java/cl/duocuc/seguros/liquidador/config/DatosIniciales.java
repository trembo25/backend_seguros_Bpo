package cl.duocuc.seguros.liquidador.config;

import cl.duocuc.seguros.liquidador.model.EstadoSiniestro;
import cl.duocuc.seguros.liquidador.model.Siniestro;
import cl.duocuc.seguros.liquidador.repository.SiniestroRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final SiniestroRepository siniestros;

    @Value("${app.seed-demo:true}")
    private boolean seedDemo;

    public DatosIniciales(SiniestroRepository siniestros) {
        this.siniestros = siniestros;
    }

    @Override
    public void run(String... args) {
        if (!seedDemo || siniestros.count() > 0) return;

        Siniestro s1 = new Siniestro("SIN-2026-001", "Vehicular", "Colisión trasera en Av. Apoquindo",
                LocalDate.now().minusDays(10), 1L, 4L);
        s1.setEstado(EstadoSiniestro.DOCUMENTACION_PENDIENTE);
        s1.agregarDocumento("Parte Policial", "Copia del parte emitido por Carabineros");
        siniestros.save(s1);

        Siniestro s2 = new Siniestro("SIN-2026-002", "Hogar", "Filtración de agua en cocina",
                LocalDate.now().minusDays(5), 2L, 5L);
        s2.setEstado(EstadoSiniestro.EN_REVISION);
        siniestros.save(s2);

        Siniestro s3 = new Siniestro("SIN-2026-003", "Vehicular", "Robo de espejos laterales",
                LocalDate.now().minusDays(20), 3L, 4L);
        s3.setEstado(EstadoSiniestro.LIQUIDADO);
        siniestros.save(s3);
    }
}
