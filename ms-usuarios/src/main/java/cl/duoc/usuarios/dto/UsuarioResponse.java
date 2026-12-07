package cl.duoc.usuarios.dto;

import cl.duoc.usuarios.model.Rol;
import cl.duoc.usuarios.model.Usuario;

// Lo que el microservicio devuelve de un usuario. Nunca incluye la clave ni la respuesta de seguridad.
public record UsuarioResponse(Long id, String nombre, String correo, String telefono, Rol rol) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getTelefono(), u.getRol());
    }
}
