package cl.duocuc.seguros.liquidador.repository;

import cl.duocuc.seguros.liquidador.model.EstadoSiniestro;
import cl.duocuc.seguros.liquidador.model.Siniestro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SiniestroRepository extends JpaRepository<Siniestro, Long> {
    Optional<Siniestro> findByNumero(String numero);
    List<Siniestro> findByIdLiquidadorOrderByFechaSiniestroDesc(Long idLiquidador);
    List<Siniestro> findByIdLiquidadorAndEstadoOrderByFechaSiniestroDesc(Long idLiquidador, EstadoSiniestro estado);
    List<Siniestro> findByIdAseguradoOrderByFechaSiniestroDesc(Long idAsegurado);
    List<Siniestro> findAllByOrderByFechaSiniestroDesc();
    List<Siniestro> findByEstadoOrderByFechaSiniestroDesc(EstadoSiniestro estado);
}
