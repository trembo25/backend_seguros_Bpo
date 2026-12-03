package cl.duocuc.seguros.liquidador.service;

import cl.duocuc.seguros.liquidador.client.AuthClient;
import cl.duocuc.seguros.liquidador.client.UsuarioRemoto;
import cl.duocuc.seguros.liquidador.dto.*;
import cl.duocuc.seguros.liquidador.exception.ApiException;
import cl.duocuc.seguros.liquidador.model.DocumentoSolicitado;
import cl.duocuc.seguros.liquidador.model.EstadoSiniestro;
import cl.duocuc.seguros.liquidador.model.Siniestro;
import cl.duocuc.seguros.liquidador.repository.SiniestroRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LiquidadorService {

    private final SiniestroRepository siniestros;
    private final AuthClient auth;

    public LiquidadorService(SiniestroRepository siniestros, AuthClient auth) {
        this.siniestros = siniestros;
        this.auth = auth;
    }

    @Transactional(readOnly = true)
    public List<SiniestroResumen> listar(Long idLiquidador, EstadoSiniestro estado) {
        List<Siniestro> lista = (estado == null)
                ? siniestros.findByIdLiquidadorOrderByFechaSiniestroDesc(idLiquidador)
                : siniestros.findByIdLiquidadorAndEstadoOrderByFechaSiniestroDesc(idLiquidador, estado);
        return lista.stream().map(SiniestroResumen::de).toList();
    }

    @Transactional(readOnly = true)
    public SiniestroDetalle detalle(Long idLiquidador, String numero) {
        Siniestro s = buscarAsignado(idLiquidador, numero);
        return SiniestroDetalle.de(s);
    }

    @Transactional
    public SiniestroDetalle crear(Long idLiquidador, String authorization, CrearSiniestroRequest r) {
        UsuarioRemoto u;
        try {
            u = auth.usuarioPorId(authorization, r.idAsegurado());
        } catch (FeignException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "El asegurado no existe");
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Error al consultar auth-service");
        }
        if (!"ASEGURADO".equals(u.rol())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El usuario indicado no es asegurado");
        }
        String numero = "SIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Siniestro s = new Siniestro(numero, r.tipo().trim(), r.descripcion().trim(),
                r.fechaSiniestro(), r.idAsegurado(), idLiquidador);
        return SiniestroDetalle.de(siniestros.save(s));
    }

    @Transactional
    public SiniestroDetalle cambiarEstado(Long idLiquidador, String numero, EstadoSiniestro nuevoEstado) {
        Siniestro s = buscarAsignado(idLiquidador, numero);
        if (s.estaCerrado()) {
            throw new ApiException(HttpStatus.CONFLICT, "El siniestro ya está cerrado");
        }
        s.setEstado(nuevoEstado);
        return SiniestroDetalle.de(siniestros.save(s));
    }

    @Transactional
    public DocumentoResponse solicitarDocumento(Long idLiquidador, String numero, SolicitarDocumentoRequest r) {
        Siniestro s = buscarAsignado(idLiquidador, numero);
        if (s.estaCerrado()) {
            throw new ApiException(HttpStatus.CONFLICT, "El siniestro ya está cerrado");
        }
        DocumentoSolicitado doc = s.agregarDocumento(r.nombre().trim(), r.descripcion());
        s.setEstado(EstadoSiniestro.DOCUMENTACION_PENDIENTE);
        siniestros.save(s);
        return DocumentoResponse.de(doc);
    }

    @Transactional
    public SiniestroDetalle marcarRecibido(Long idLiquidador, String numero, Long idDocumento) {
        Siniestro s = buscarAsignado(idLiquidador, numero);
        DocumentoSolicitado doc = s.getDocumentos().stream()
                .filter(d -> d.getId().equals(idDocumento))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Documento no encontrado"));
        doc.setRecibido(true);
        return SiniestroDetalle.de(siniestros.save(s));
    }

    @Transactional
    public SiniestroDetalle eliminarDocumento(Long idLiquidador, String numero, Long idDocumento) {
        Siniestro s = buscarAsignado(idLiquidador, numero);
        boolean eliminado = s.getDocumentos().removeIf(d -> d.getId().equals(idDocumento));
        if (!eliminado) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Documento no encontrado");
        }
        return SiniestroDetalle.de(siniestros.save(s));
    }

    private Siniestro buscarAsignado(Long idLiquidador, String numero) {
        Siniestro s = siniestros.findByNumero(numero)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));
        if (s.getIdLiquidador() == null || !s.getIdLiquidador().equals(idLiquidador)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Este siniestro no está asignado a ti");
        }
        return s;
    }
}
