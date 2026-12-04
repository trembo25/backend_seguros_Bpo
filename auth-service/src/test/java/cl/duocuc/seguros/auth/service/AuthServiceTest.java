package cl.duocuc.seguros.auth.service;

import cl.duocuc.seguros.auth.dto.*;
import cl.duocuc.seguros.auth.exception.ApiException;
import cl.duocuc.seguros.auth.model.Rol;
import cl.duocuc.seguros.auth.repository.RolRepository;
import cl.duocuc.seguros.auth.repository.UsuarioRepository;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "app.seed-demo=false",
        "spring.mail.username=noreply@bposeguros.cl"
})
@ActiveProfiles("h2")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private JavaMailSender mailSender;

    @BeforeEach
    void prepararDatos() {
        usuarioRepository.deleteAll();
        reset(mailSender);
        when(mailSender.createMimeMessage()).thenAnswer(inv -> new MimeMessage((Session) null));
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
    void adminCreaAnalistaYLiquidadorConCorreoCorporativoYClaveTemporal() throws Exception {
        CrearUsuarioInternoRequest reqAnalista = new CrearUsuarioInternoRequest(
                "Álvaro", "González", "17111222-3", "ANALISTA", "alvaro.personal@gmail.com"
        );
        UsuarioInternoResponse resp = authService.crearUsuarioInterno(reqAnalista);
        assertTrue(resp.correo().matches("^al\\.gonzalez\\d{2}@bposeguros\\.cl$"));
        assertEquals("alvaro.personal@gmail.com", resp.correoPersonal());
        assertEquals("ACTIVO", resp.estado());

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(captor.capture());
        MimeMessage enviado = captor.getValue();
        assertEquals("alvaro.personal@gmail.com", enviado.getAllRecipients()[0].toString());

        Matcher matcher = Pattern.compile("Tmp@\\d{4}[A-Za-z]{2}").matcher(extraerTexto(enviado));
        assertTrue(matcher.find());
        String claveTemporal = matcher.group();

        LoginResponse login = authService.login(new LoginRequest(resp.correo(), claveTemporal));
        assertTrue(login.usuario().claveTemporal());
    }

    @Test
    void noSePuedeCrearSegundoAdmin() {
        CrearUsuarioInternoRequest reqAdmin = new CrearUsuarioInternoRequest(
                "Otro", "Admin", "16999888-7", "ADMIN", "otro.admin@gmail.com"
        );
        ApiException ex = assertThrows(ApiException.class, () -> authService.crearUsuarioInterno(reqAdmin));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    private String extraerTexto(Part part) throws Exception {
        Object content = part.getContent();
        if (content instanceof String s) return s;
        if (content instanceof Multipart mp) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < mp.getCount(); i++) {
                sb.append(extraerTexto(mp.getBodyPart(i)));
            }
            return sb.toString();
        }
        return "";
    }
}
