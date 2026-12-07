package cl.duoc.usuarios.exception;

import org.springframework.http.HttpStatus;

// Correo, clave o respuesta de seguridad incorrectos -> 401 Unauthorized.
// El mensaje no dice cuál de los dos falló, para no revelar qué correos existen.
public class CredencialesInvalidasException extends UsuarioException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus estado() {
        return HttpStatus.UNAUTHORIZED;
    }
}
