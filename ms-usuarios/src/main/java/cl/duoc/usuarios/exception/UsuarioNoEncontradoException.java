package cl.duoc.usuarios.exception;

import org.springframework.http.HttpStatus;

// No existe un usuario con ese id -> 404 Not Found
public class UsuarioNoEncontradoException extends UsuarioException {

    public UsuarioNoEncontradoException() {
        super("El usuario no existe");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.NOT_FOUND;
    }
}
