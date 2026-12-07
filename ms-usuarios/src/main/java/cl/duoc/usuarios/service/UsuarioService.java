package cl.duoc.usuarios.service;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import cl.duoc.usuarios.dto.LoginRequest;
import cl.duoc.usuarios.dto.PerfilRequest;
import cl.duoc.usuarios.dto.RecuperarRequest;
import cl.duoc.usuarios.dto.RegistroRequest;
import cl.duoc.usuarios.exception.AccesoDenegadoException;
import cl.duoc.usuarios.exception.CorreoDuplicadoException;
import cl.duoc.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.usuarios.exception.UsuarioNoEncontradoException;
import cl.duoc.usuarios.model.Rol;
import cl.duoc.usuarios.model.Usuario;
import cl.duoc.usuarios.repository.UsuarioRepository;

// Lógica de negocio de los usuarios: el controlador llama al servicio y el servicio al repositorio
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final HashClave hashClave;

    public UsuarioService(UsuarioRepository repository, HashClave hashClave) {
        this.repository = repository;
        this.hashClave = hashClave;
    }

    // Crea una cuenta nueva. Siempre con rol CLIENTE
    public Usuario registrar(RegistroRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        if (repository.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoDuplicadoException();
        }
        Usuario u = new Usuario();
        u.setNombre(datos.nombre().trim());
        u.setCorreo(correo);
        u.setTelefono(textoOpcional(datos.telefono()));
        u.setClaveHash(hashClave.generar(datos.clave()));
        u.setRespuestaHash(hashClave.generar(normalizarRespuesta(datos.respuestaSeguridad())));
        u.setRol(Rol.CLIENTE);
        return repository.save(u);
    }

    // Devuelve el usuario si el correo y la clave son correctos
    public Usuario login(LoginRequest datos) {
        Usuario u = repository.findByCorreoIgnoreCase(normalizarCorreo(datos.correo()))
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o clave incorrectos"));
        if (!hashClave.coincide(datos.clave(), u.getClaveHash())) {
            throw new CredencialesInvalidasException("Correo o clave incorrectos");
        }
        return u;
    }

    // Cambia la clave si la respuesta de seguridad es correcta
    public void recuperarClave(RecuperarRequest datos) {
        Usuario u = repository.findByCorreoIgnoreCase(normalizarCorreo(datos.correo()))
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o respuesta incorrectos"));
        if (!hashClave.coincide(normalizarRespuesta(datos.respuestaSeguridad()), u.getRespuestaHash())) {
            throw new CredencialesInvalidasException("Correo o respuesta incorrectos");
        }
        u.setClaveHash(hashClave.generar(datos.nuevaClave()));
        repository.save(u);
    }

    // Un usuario puede ver su propio perfil; el administrador puede ver cualquiera
    public Usuario buscar(Long id, Long idSolicitante) {
        exigirMismoUsuarioOAdmin(id, idSolicitante);
        return repository.findById(id).orElseThrow(UsuarioNoEncontradoException::new);
    }

    // "Mi perfil": solo nombre y teléfono
    public Usuario actualizarPerfil(Long id, PerfilRequest datos, Long idSolicitante) {
        exigirMismoUsuarioOAdmin(id, idSolicitante);
        Usuario u = repository.findById(id).orElseThrow(UsuarioNoEncontradoException::new);
        u.setNombre(datos.nombre().trim());
        u.setTelefono(textoOpcional(datos.telefono()));
        return repository.save(u);
    }

    // ---- Solo administrador ----

    public List<Usuario> listar(Long idSolicitante) {
        exigirAdmin(idSolicitante);
        return repository.findAll(Sort.by("id"));
    }

    public Usuario cambiarRol(Long id, Rol rol, Long idSolicitante) {
        exigirAdmin(idSolicitante);
        Usuario u = repository.findById(id).orElseThrow(UsuarioNoEncontradoException::new);
        u.setRol(rol);
        return repository.save(u);
    }

    public void eliminar(Long id, Long idSolicitante) {
        exigirAdmin(idSolicitante);
        if (id.equals(idSolicitante)) {
            // Evita que el administrador se borre a sí mismo y la app quede sin administrador
            throw new AccesoDenegadoException();
        }
        if (!repository.existsById(id)) {
            throw new UsuarioNoEncontradoException();
        }
        repository.deleteById(id);
    }

    // ---- Reglas de acceso ----

    private void exigirAdmin(Long idSolicitante) {
        Usuario solicitante = repository.findById(idSolicitante).orElseThrow(AccesoDenegadoException::new);
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            throw new AccesoDenegadoException();
        }
    }

    private void exigirMismoUsuarioOAdmin(Long id, Long idSolicitante) {
        if (!id.equals(idSolicitante)) {
            exigirAdmin(idSolicitante);
        }
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    // La respuesta se compara sin importar mayúsculas ni espacios ("Firulais " = "firulais")
    private String normalizarRespuesta(String respuesta) {
        return respuesta.trim().toLowerCase(Locale.ROOT);
    }

    private String textoOpcional(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
