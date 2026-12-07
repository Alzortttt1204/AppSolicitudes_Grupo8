package cl.duoc.usuarios.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duoc.usuarios.model.Rol;
import cl.duoc.usuarios.model.Usuario;
import cl.duoc.usuarios.repository.UsuarioRepository;
import cl.duoc.usuarios.service.HashClave;

// Al arrancar por primera vez (tabla vacía) crea un usuario de prueba por cada rol.
// Son datos ficticios para la demo; las claves se guardan con hash como cualquier otra.
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final HashClave hashClave;

    public DatosIniciales(UsuarioRepository repository, HashClave hashClave) {
        this.repository = repository;
        this.hashClave = hashClave;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        crear("Ana Administradora", "admin@demo.cl", "admin123", Rol.ADMINISTRADOR);
        crear("Sergio Supervisor", "supervisor@demo.cl", "super123", Rol.SUPERVISOR);
        crear("Tomás Técnico", "tecnico@demo.cl", "tecnico123", Rol.TECNICO);
        crear("Carla Cliente", "cliente@demo.cl", "cliente123", Rol.CLIENTE);
    }

    private void crear(String nombre, String correo, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setClaveHash(hashClave.generar(clave));
        // Respuesta a "¿Nombre de tu primera mascota?" para probar la recuperación
        u.setRespuestaHash(hashClave.generar("firulais"));
        u.setRol(rol);
        repository.save(u);
    }
}
