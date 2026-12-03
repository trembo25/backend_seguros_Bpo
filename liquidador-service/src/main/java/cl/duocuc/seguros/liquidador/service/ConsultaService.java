package cl.duocuc.seguros.liquidador.service;

import cl.duocuc.seguros.liquidador.client.AuthClient;
import cl.duocuc.seguros.liquidador.client.UsuarioRemoto;
import cl.duocuc.seguros.liquidador.dto.*;
import cl.duocuc.seguros.liquidador.exception.ApiException;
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
public class ConsultaService {

    private final SiniestroRepository siniestros;
    private final AuthClient auth;

    public ConsultaService(SiniestroRepository siniestros, AuthClient auth) {
        this.siniestros = siniestros;
        this.auth = auth;
    }

    @Transactional
    public SiniestroDetalle crearPorAsegurado(Long idAsegurado, CrearSiniestroAseguradoRequest r) {
        String numero = "SIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Siniestro s = new Siniestro(numero, r.tipo().trim(), r.descripcion().trim(),
                r.fechaSiniestro(), idAsegurado, null);
        s.setEstado(EstadoSiniestro.PENDIENTE);
        return SiniestroDetalle.de(siniestros.save(s));
    }

    @Transactional(readOnly = true)
    public List<SiniestroResumen> siniestrosDelAsegurado(Long idAsegurado) {
        return siniestros.findByIdAseguradoOrderByFechaSiniestroDesc(idAsegurado)
                .stream().map(SiniestroResumen::de).toList();
    }

    @Transactional(readOnly = true)
    public SiniestroDetalle detalleDelAsegurado(Long idAsegurado, String numero) {
        Siniestro s = siniestros.findByNumero(numero)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));
        if (!s.getIdAsegurado().equals(idAsegurado)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El siniestro no pertenece al asegurado");
        }
        return SiniestroDetalle.de(s);
    }

    @Transactional(readOnly = true)
    public List<SiniestroAnalista> todos(EstadoSiniestro estado) {
        List<Siniestro> lista = (estado == null)
                ? siniestros.findAllByOrderByFechaSiniestroDesc()
                : siniestros.findByEstadoOrderByFechaSiniestroDesc(estado);
        return lista.stream().map(SiniestroAnalista::de).toList();
    }

    @Transactional(readOnly = true)
    public SiniestroDetalle detalleAnalista(String numero) {
        Siniestro s = siniestros.findByNumero(numero)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));
        return SiniestroDetalle.de(s);
    }

    @Transactional
    public SiniestroAnalista confirmarAnalista(String numero, ConfirmarSiniestroRequest r) {
        Siniestro s = siniestros.findByNumero(numero)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));
        if (s.estaCerrado()) {
            throw new ApiException(HttpStatus.CONFLICT, "El siniestro ya está cerrado");
        }
        if (s.getEstado() != EstadoSiniestro.PENDIENTE) {
            throw new ApiException(HttpStatus.CONFLICT, "Solo se pueden confirmar siniestros en estado PENDIENTE");
        }
        boolean aprobado = (r == null || r.aprobado() == null) || Boolean.TRUE.equals(r.aprobado());
        s.setEstado(aprobado ? EstadoSiniestro.CONFIRMADO : EstadoSiniestro.RECHAZADO);
        return SiniestroAnalista.de(siniestros.save(s));
    }

    @Transactional
    public SiniestroAnalista reasignar(String authorization, String numero, Long idLiquidador) {
        Siniestro s = siniestros.findByNumero(numero)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Siniestro no encontrado"));
        if (s.estaCerrado()) {
            throw new ApiException(HttpStatus.CONFLICT, "El siniestro ya está cerrado");
        }
        if (s.getEstado() == EstadoSiniestro.PENDIENTE) {
            throw new ApiException(HttpStatus.CONFLICT, "Debes confirmar los datos del siniestro antes de asignarlo a un liquidador");
        }
        UsuarioRemoto u;
        try {
            u = auth.usuarioPorId(authorization, idLiquidador);
        } catch (FeignException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Liquidador no encontrado");
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Error al consultar auth-service");
        }
        if (!"LIQUIDADOR".equals(u.rol())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El usuario indicado no es liquidador");
        }
        s.setIdLiquidador(idLiquidador);
        if (s.getEstado() == EstadoSiniestro.CONFIRMADO) {
            s.setEstado(EstadoSiniestro.EN_REVISION);
        }
        return SiniestroAnalista.de(siniestros.save(s));
    }
}
