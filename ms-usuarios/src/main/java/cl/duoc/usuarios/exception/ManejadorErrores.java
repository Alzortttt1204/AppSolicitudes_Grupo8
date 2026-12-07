package cl.duoc.usuarios.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Convierte las excepciones en respuestas JSON con un mensaje claro: {"mensaje": "..."}
@RestControllerAdvice
public class ManejadorErrores {

    // Nuestros errores: el código HTTP lo decide cada subclase (polimorfismo)
    @ExceptionHandler(UsuarioException.class)
    public ResponseEntity<Map<String, Object>> errorUsuario(UsuarioException e) {
        return ResponseEntity.status(e.estado()).body(Map.of("mensaje", e.getMessage()));
    }

    // @Valid falló: 400 con el mensaje de cada campo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> datosInvalidos(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> campos.putIfAbsent(error.getField(), error.getDefaultMessage()));
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("mensaje", "Datos inválidos");
        cuerpo.put("campos", campos);
        return ResponseEntity.badRequest().body(cuerpo);
    }

    // Un parámetro con un valor que no corresponde, por ejemplo ?rol=JEFE -> 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("mensaje", "Valor no válido para " + e.getName()));
    }
}
