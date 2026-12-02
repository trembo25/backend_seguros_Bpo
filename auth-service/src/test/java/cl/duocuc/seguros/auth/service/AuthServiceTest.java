package cl.duocuc.seguros.auth.service;

import cl.duocuc.seguros.auth.dto.*;
import cl.duocuc.seguros.auth.exception.ApiException;
import cl.duocuc.seguros.auth.model.Rol;
import cl.duocuc.seguros.auth.model.Usuario;
import cl.duocuc.seguros.auth.repository.RolRepository;
import cl.duocuc.seguros.auth.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"app.seed-demo=false"})
@ActiveProfiles("h2")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void prepararDatos() {
        usuarioRepository.deleteAll();
        for (String nombre : java.util.List.of("ASEGURADO", "LIQUIDADOR", "ANALISTA", "ADMIN")) {
            if (rolRepository.findByNombre(nombre).isEmpty()) {
                rolRepository.save(new Rol(nombre));
            }
        }
    }

    @Test
    void registroAseguradoQuedaPendienteYAutorizacionPermiteLogin() {
        RegistroRequest reg = new RegistroRequest(
                "Carlos Perez", "18456123-9", "carlos@correo.cl",
                "Clave123!", "perro", "santiago", "azul"
        );
        UsuarioResponse creado = authService.registrar(reg);
        assertEquals("ASEGURADO", creado.rol());
        assertEquals("PENDIENTE", creado.estado());

        ApiException exPendiente = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("carlos@correo.cl", "Clave123!")));
        assertEquals(HttpStatus.FORBIDDEN, exPendiente.getStatus());

        AutorizarAseguradoResponse autorizado = authService.autorizarAsegurado(
                creado.id(), new AutorizarAseguradoRequest(true, "Documentos verificados"));
        assertEquals("ACTIVO", autorizado.estado());

        LoginResponse login = authService.login(new LoginRequest("carlos@correo.cl", "Clave123!"));
        assertNotNull(login.token());
        assertEquals("ACTIVO", login.usuario().estado());
    }

    @Test
    void adminCreaAnalistaYLiquidadorConCorreoCorporativoYClaveTemporal() {
        CrearUsuarioInternoRequest reqAnalista = new CrearUsuarioInternoRequest(
                "Álvaro", "González", "17111222-3", "ANALISTA"
        );
        UsuarioInternoResponse resp = authService.crearUsuarioInterno(reqAnalista);
        assertTrue(resp.correo().matches("^al\\.gonzalez\\d{2}@bposeguros\\.cl$"));
        assertNotNull(resp.claveTemporal());
        assertTrue(resp.claveTemporal().startsWith("Tmp@"));
        assertEquals("ACTIVO", resp.estado());

        LoginResponse login = authService.login(new LoginRequest(resp.correo(), resp.claveTemporal()));
        assertTrue(login.usuario().claveTemporal());
    }

    @Test
    void noSePuedeCrearSegundoAdmin() {
        CrearUsuarioInternoRequest reqAdmin = new CrearUsuarioInternoRequest(
                "Otro", "Admin", "16999888-7", "ADMIN"
        );
        ApiException ex = assertThrows(ApiException.class, () -> authService.crearUsuarioInterno(reqAdmin));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }
}
