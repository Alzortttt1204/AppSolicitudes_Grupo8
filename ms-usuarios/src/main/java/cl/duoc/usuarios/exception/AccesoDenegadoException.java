package cl.duoc.usuarios.exception;

import org.springframework.http.HttpStatus;

// El usuario que hace la petición no tiene el rol necesario -> 403 Forbidden
public class AccesoDenegadoException extends UsuarioException {

    public AccesoDenegadoException() {
        super("No tienes permisos para esta acción");
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.FORBIDDEN;
    }
}
