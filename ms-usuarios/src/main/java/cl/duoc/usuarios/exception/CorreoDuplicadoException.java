package cl.duoc.usuarios.exception;

import org.springframework.http.HttpStatus;

// Registro con un correo que ya tiene cuenta -> 409 Conflict
public class CorreoDuplicadoException extends UsuarioException {

    public CorreoDuplicadoException() {
        super("Ya existe una cuenta con ese correo");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.CONFLICT;
    }
}
