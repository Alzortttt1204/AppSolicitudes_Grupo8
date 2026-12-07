package cl.duoc.usuarios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.usuarios.dto.LoginRequest;
import cl.duoc.usuarios.dto.PerfilRequest;
import cl.duoc.usuarios.dto.RecuperarRequest;
import cl.duoc.usuarios.dto.RegistroRequest;
import cl.duoc.usuarios.dto.UsuarioResponse;
import cl.duoc.usuarios.model.Rol;
import cl.duoc.usuarios.service.UsuarioService;
import jakarta.validation.Valid;

// Endpoints REST de usuarios que consume la app móvil con Retrofit.
// Las acciones protegidas reciben el id de quien las pide en la cabecera X-Usuario-Id.
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // POST /api/usuarios/registro -> crea una cuenta CLIENTE (201), 409 si el correo ya existe
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.desde(service.registrar(datos)));
    }

    // POST /api/usuarios/login -> el usuario con su rol (200), o 401
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest datos) {
        return UsuarioResponse.desde(service.login(datos));
    }

    // POST /api/usuarios/recuperar -> cambia la clave (204), o 401 si la respuesta no coincide
    @PostMapping("/recuperar")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody RecuperarRequest datos) {
        service.recuperarClave(datos);
        return ResponseEntity.noContent().build();
    }

    // GET /api/usuarios/{id} -> perfil (el propio, o cualquiera si es administrador)
    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id, @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        return UsuarioResponse.desde(service.buscar(id, idSolicitante));
    }

    // PUT /api/usuarios/{id} -> edita nombre y teléfono
    @PutMapping("/{id}")
    public UsuarioResponse actualizarPerfil(@PathVariable Long id, @Valid @RequestBody PerfilRequest datos,
                                            @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        return UsuarioResponse.desde(service.actualizarPerfil(id, datos, idSolicitante));
    }

    // GET /api/usuarios -> todos los usuarios (solo administrador, si no 403)
    @GetMapping
    public List<UsuarioResponse> listar(@RequestHeader("X-Usuario-Id") Long idSolicitante) {
        return service.listar(idSolicitante).stream().map(UsuarioResponse::desde).toList();
    }

    // PUT /api/usuarios/{id}/rol?rol=TECNICO -> cambia el rol (solo administrador)
    @PutMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @RequestParam Rol rol,
                                      @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        return UsuarioResponse.desde(service.cambiarRol(id, rol, idSolicitante));
    }

    // DELETE /api/usuarios/{id} -> elimina una cuenta (solo administrador, 204)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @RequestHeader("X-Usuario-Id") Long idSolicitante) {
        service.eliminar(id, idSolicitante);
        return ResponseEntity.noContent().build();
    }
}
