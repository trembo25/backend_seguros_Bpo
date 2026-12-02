package cl.duocuc.seguros.liquidador.dto;

import cl.duocuc.seguros.liquidador.model.DocumentoSolicitado;

public record DocumentoResponse(Long id, String nombre, String descripcion, boolean recibido) {
    public static DocumentoResponse de(DocumentoSolicitado d) {
        return new DocumentoResponse(d.getId(), d.getNombre(), d.getDescripcion(), d.isRecibido());
    }
}
