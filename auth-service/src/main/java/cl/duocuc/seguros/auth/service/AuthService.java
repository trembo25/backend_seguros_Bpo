package cl.duocuc.seguros.auth.service;

import cl.duocuc.seguros.auth.dto.*;
import cl.duocuc.seguros.auth.exception.ApiException;
import cl.duocuc.seguros.auth.model.Rol;
import cl.duocuc.seguros.auth.model.Usuario;
import cl.duocuc.seguros.auth.repository.RolRepository;
import cl.duocuc.seguros.auth.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private static final String DOMINIO_CORPORATIVO = "@bposeguros.cl";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final CorreoService correoService;

    @Autowired
    public AuthService(UsuarioRepository usuarios, RolRepository roles,
                       PasswordEncoder encoder, JwtService jwt, CorreoService correoService) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
        this.jwt = jwt;
        this.correoService = correoService;
    }

    public AuthService(UsuarioRepository usuarios, RolRepository roles,
                       PasswordEncoder encoder, JwtService jwt) {
        this(usuarios, roles, encoder, jwt, null);
    }

    public static String normalizar(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
    }

    private String limpiarParaCorreo(String texto) {
        String sinAcentos = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinAcentos.replaceAll("[^a-zA-Z]", "").toLowerCase(Locale.ROOT);
    }

    private String generarCorreoCorporativoUnico(String nombre, String apellido) {
        String nombreLimpio = limpiarParaCorreo(nombre);
        String apellidoLimpio = limpiarParaCorreo(apellido);
        if (nombreLimpio.length() < 2 || apellidoLimpio.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "El nombre debe tener al menos 2 letras y el apellido al menos 1 letra válida");
        }
        String prefijo = nombreLimpio.substring(0, 2) + "." + apellidoLimpio;
        String correo;
        int intentos = 0;
        do {
            int numeroAleatorio = RANDOM.nextInt(100);
            correo = String.format("%s%02d%s", prefijo, numeroAleatorio, DOMINIO_CORPORATIVO);
            intentos++;
            if (intentos > 200) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "No fue posible generar un correo corporativo disponible");
            }
        } while (usuarios.existsByCorreo(correo));
        return correo;
    }

    private String generarClaveTemporal() {
        int numero = 1000 + RANDOM.nextInt(9000);
        char letraMayus = (char) ('A' + RANDOM.nextInt(26));
        char letraMinus = (char) ('a' + RANDOM.nextInt(26));
        return "Tmp@" + numero + letraMayus + letraMinus;
    }

    private void validarContrasena(String clave) {
        boolean ok = clave.length() >= 8
                && clave.chars().anyMatch(Character::isUpperCase)
                && clave.chars().anyMatch(Character::isDigit)
                && clave.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
        if (!ok) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial");
        }
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest r) {
        String correo = r.correo().trim().toLowerCase(Locale.ROOT);
        String rut = r.rut().trim();
        if (usuarios.existsByCorreo(correo) || usuarios.existsByRut(rut)) {
            throw new ApiException(HttpStatus.CONFLICT, "El correo o RUT ingresado ya está registrado");
        }
        validarContrasena(r.contrasena());

        Rol rol = roles.findByNombre("ASEGURADO")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Falta el rol ASEGURADO"));

        Usuario u = new Usuario(r.nombre().trim(), rut, correo, encoder.encode(r.contrasena()), rol);
        u.setEstado("PENDIENTE");
        u.setClaveTemporal(false);
        u.setRespuestas(
                encoder.encode(normalizar(r.respuesta1())),
                encoder.encode(normalizar(r.respuesta2())),
                encoder.encode(normalizar(r.respuesta3())));
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public UsuarioInternoResponse crearUsuarioInterno(CrearUsuarioInternoRequest r) {
        String rolSolicitado = r.rol().trim().toUpperCase(Locale.ROOT);
        if ("ADMIN".equals(rolSolicitado)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo puede existir un usuario ADMIN en el sistema");
        }
        if (!"LIQUIDADOR".equals(rolSolicitado) && !"ANALISTA".equals(rolSolicitado)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "El administrador solo puede crear usuarios con rol LIQUIDADOR o ANALISTA");
        }

        String rut = r.rut().trim();
        if (usuarios.existsByRut(rut)) {
            throw new ApiException(HttpStatus.CONFLICT, "El RUT ingresado ya está registrado");
        }

        String correoPersonal = r.correoPersonal().trim().toLowerCase(Locale.ROOT);
        if (correoPersonal.endsWith(DOMINIO_CORPORATIVO)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Debes ingresar el correo personal del usuario, no un correo @bposeguros.cl");
        }

        Rol rol = roles.findByNombre(rolSolicitado)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Falta el rol " + rolSolicitado));

        String correoCorporativo = generarCorreoCorporativoUnico(r.nombre(), r.apellido());
        String claveTemporal = generarClaveTemporal();
        String nombreCompleto = r.nombre().trim() + " " + r.apellido().trim();

        Usuario u = new Usuario(nombreCompleto, rut, correoCorporativo, encoder.encode(claveTemporal), rol);
        u.setEstado("ACTIVO");
        u.setClaveTemporal(true);

        Usuario guardado = usuarios.save(u);

        if (correoService != null) {
            correoService.enviarCredencialesUsuarioInterno(
                    correoPersonal,
                    nombreCompleto,
                    rolSolicitado,
                    correoCorporativo,
                    claveTemporal
            );
        }

        return UsuarioInternoResponse.de(guardado, correoPersonal);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest r) {
        Usuario u = usuarios.findByCorreo(r.correo().trim().toLowerCase(Locale.ROOT))
                .filter(Usuario::isActivo)
                .filter(x -> encoder.matches(r.contrasena(), x.getClaveHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        if ("RECHAZADO".equals(u.getEstado())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Tu solicitud de registro fue rechazada por un analista");
        }
        if (!"ACTIVO".equals(u.getEstado())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Tu cuenta está pendiente de aprobación por un analista");
        }

        return new LoginResponse(jwt.generarToken(u), UsuarioResponse.de(u));
    }

    @Transactional(readOnly = true)
    public ResetTokenResponse validarRespuestas(ValidarRespuestasRequest r) {
        Usuario u = usuarios.findByCorreo(r.correo().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Las respuestas no coinciden"));
        boolean ok = u.getRespuesta1Hash() != null
                && encoder.matches(normalizar(r.respuesta1()), u.getRespuesta1Hash())
                && encoder.matches(normalizar(r.respuesta2()), u.getRespuesta2Hash())
                && encoder.matches(normalizar(r.respuesta3()), u.getRespuesta3Hash());
        if (!ok) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Las respuestas no coinciden");
        }
        return new ResetTokenResponse(jwt.generarTokenReset(u));
    }

    @Transactional
    public MensajeResponse nuevaContrasena(NuevaContrasenaRequest r) {
        Long id = jwt.idDesdeTokenReset(r.resetToken());
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        validarContrasena(r.nuevaContrasena());
        u.setClaveHash(encoder.encode(r.nuevaContrasena()));
        u.setClaveTemporal(false);
        return new MensajeResponse("Contraseña actualizada");
    }

    @Transactional
    public MensajeResponse cambiarContrasena(Long idUsuario, CambiarContrasenaRequest r) {
        Usuario u = usuarios.findById(idUsuario)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (!encoder.matches(r.contrasenaActual(), u.getClaveHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La contraseña actual es incorrecta");
        }
        validarContrasena(r.nuevaContrasena());
        u.setClaveHash(encoder.encode(r.nuevaContrasena()));
        u.setClaveTemporal(false);
        return new MensajeResponse("Contraseña actualizada");
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(Long idUsuario, ActualizarPerfilRequest r) {
        Usuario u = usuarios.findById(idUsuario)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (r.nombre() != null && !r.nombre().trim().isEmpty()) {
            u.setNombre(r.nombre().trim());
        }

        if (r.correo() != null && !r.correo().trim().isEmpty()) {
            String nuevoCorreo = r.correo().trim().toLowerCase(Locale.ROOT);
            if (!nuevoCorreo.equalsIgnoreCase(u.getCorreo())) {
                if (!"ASEGURADO".equals(u.getRol().getNombre())) {
                    throw new ApiException(HttpStatus.FORBIDDEN,
                            "No está permitido modificar el correo corporativo");
                }
                if (usuarios.existsByCorreo(nuevoCorreo)) {
                    throw new ApiException(HttpStatus.CONFLICT, "El correo ingresado ya está registrado");
                }
                u.setCorreo(nuevoCorreo);
            }
        }

        if (r.foto() != null) {
            u.setFoto(r.foto().isBlank() ? null : r.foto());
        }

        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return usuarios.findById(id)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarPorRol(String rol) {
        return usuarios.findByRol_NombreAndActivoTrueOrderByNombreAsc(rol.trim().toUpperCase(Locale.ROOT))
                .stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarPendientes() {
        return usuarios.findByEstadoOrderByNombreAsc("PENDIENTE")
                .stream().map(UsuarioResponse::de).toList();
    }

    @Transactional
    public AutorizarAseguradoResponse autorizarAsegurado(Long id, AutorizarAseguradoRequest request) {
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (!"ASEGURADO".equals(u.getRol().getNombre())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se pueden autorizar cuentas de asegurados");
        }
        boolean aprobado = request != null && Boolean.TRUE.equals(request.aprobado());
        if (aprobado) {
            u.setEstado("ACTIVO");
        } else {
            u.setEstado("RECHAZADO");
        }
        Usuario actualizado = usuarios.save(u);
        String mensaje = aprobado
                ? "Asegurado autorizado correctamente"
                : "Solicitud de asegurado rechazada";
        if (request != null && request.observacion() != null && !request.observacion().isBlank()) {
            mensaje = mensaje + ": " + request.observacion().trim();
        }
        return AutorizarAseguradoResponse.de(actualizado, mensaje);
    }
}
