package cl.duocuc.seguros.auth.config;

import cl.duocuc.seguros.auth.model.Rol;
import cl.duocuc.seguros.auth.model.Usuario;
import cl.duocuc.seguros.auth.repository.RolRepository;
import cl.duocuc.seguros.auth.repository.UsuarioRepository;
import cl.duocuc.seguros.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatosIniciales implements CommandLineRunner {

    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    @Value("${app.seed-demo:true}")
    private boolean seedDemo;

    public DatosIniciales(RolRepository roles, UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.roles = roles;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        for (String nombre : List.of("ASEGURADO", "LIQUIDADOR", "ANALISTA", "ADMIN")) {
            if (roles.findByNombre(nombre).isEmpty()) {
                roles.save(new Rol(nombre));
            }
        }
        if (!seedDemo || usuarios.count() > 0) return;

        crear("Camila Rojas Fuentes", "15842371-5", "camila.rojas@correo.ejemplo", "ASEGURADO", "Clave123!");
        crear("Jorge Pizarro Contreras", "9418552-1", "jorge.pizarro@correo.ejemplo", "ASEGURADO", "Clave123!");
        crear("Valentina Soto Muñoz", "19205884-8", "vale.soto@correo.ejemplo", "ASEGURADO", "Clave123!");
        crear("Paulina Fernández Ruiz", "11111111-1", "pa.fernandez10@bposeguros.cl", "LIQUIDADOR", "Clave123!");
        crear("Matías Gallardo Silva", "12222222-2", "ma.gallardo20@bposeguros.cl", "LIQUIDADOR", "Clave123!");
        crear("Natalia Reyes Campos", "13333333-3", "na.reyes30@bposeguros.cl", "ANALISTA", "Clave123!");
        crear("Administrador BPO", "10000000-0", "admin@bposeguros.cl", "ADMIN", "Admin123!");
    }

    private void crear(String nombre, String rut, String correo, String rol, String clave) {
        Rol r = roles.findByNombre(rol).orElseThrow();
        Usuario u = new Usuario(nombre, rut, correo, encoder.encode(clave), r);
        u.setEstado("ACTIVO");
        String demo = encoder.encode(AuthService.normalizar("demo"));
        u.setRespuestas(demo, demo, demo);
        usuarios.save(u);
    }
}
