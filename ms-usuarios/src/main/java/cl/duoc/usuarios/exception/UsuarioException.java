package cl.duoc.usuarios.exception;

import org.springframework.http.HttpStatus;

// Clase base (abstracta) de los errores del microservicio.
// Cada subclase dice con qué código HTTP se responde: ManejadorErrores llama a estado()
// sin saber qué error es, y cada subclase responde lo suyo (polimorfismo).
public abstract class UsuarioException extends RuntimeException {

    protected UsuarioException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus estado();
}
