package cl.duocuc.seguros.analista.exception;

import feign.FeignException;
import org.springframework.http.HttpStatus;

public final class ErroresRemotos {

    private ErroresRemotos() {}

    public static ApiException traducir(FeignException e, String servicio) {
        int status = e.status();
        if (status == 400) return new ApiException(HttpStatus.BAD_REQUEST, "Solicitud inválida en " + servicio);
        if (status == 401) return new ApiException(HttpStatus.UNAUTHORIZED, "Token inválido o expirado");
        if (status == 403) return new ApiException(HttpStatus.FORBIDDEN, "Acceso denegado en " + servicio);
        if (status == 404) return new ApiException(HttpStatus.NOT_FOUND, "Recurso no encontrado en " + servicio);
        if (status == 409) return new ApiException(HttpStatus.CONFLICT, "Conflicto de estado en " + servicio);
        return new ApiException(HttpStatus.BAD_GATEWAY, "Error al comunicarse con " + servicio);
    }
}
