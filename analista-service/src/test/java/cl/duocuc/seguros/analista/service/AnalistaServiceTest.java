package cl.duocuc.seguros.analista.service;

import cl.duocuc.seguros.analista.client.AuthClient;
import cl.duocuc.seguros.analista.client.LiquidadorClient;
import cl.duocuc.seguros.analista.dto.AutorizarAseguradoRequest;
import cl.duocuc.seguros.analista.dto.AutorizarAseguradoResponse;
import cl.duocuc.seguros.analista.dto.UsuarioRemoto;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class AnalistaServiceTest {

    @Test
    void listarYAutorizarAseguradoPendiente() {
        AuthClient authClient = Mockito.mock(AuthClient.class);
        LiquidadorClient liquidadorClient = Mockito.mock(LiquidadorClient.class);
        AnalistaService service = new AnalistaService(authClient, liquidadorClient);

        UsuarioRemoto pendiente = new UsuarioRemoto(10L, "Ana Silva", "19123456-7", "ana@mail.cl", "ASEGURADO", "PENDIENTE");
        when(authClient.usuariosPendientes("Bearer token")).thenReturn(List.of(pendiente));

        AutorizarAseguradoRequest req = new AutorizarAseguradoRequest(true, "Aprobado");
        AutorizarAseguradoResponse respEsperada = new AutorizarAseguradoResponse(
                10L, "Ana Silva", "19123456-7", "ana@mail.cl", "ASEGURADO", "ACTIVO", "Asegurado autorizado correctamente"
        );
        when(authClient.autorizarUsuario("Bearer token", 10L, req)).thenReturn(respEsperada);

        List<UsuarioRemoto> lista = service.usuariosPendientes("Bearer token");
        assertEquals(1, lista.size());
        assertEquals("PENDIENTE", lista.get(0).estado());

        AutorizarAseguradoResponse resp = service.autorizarUsuario("Bearer token", 10L, req);
        assertEquals("ACTIVO", resp.estado());
    }
}
