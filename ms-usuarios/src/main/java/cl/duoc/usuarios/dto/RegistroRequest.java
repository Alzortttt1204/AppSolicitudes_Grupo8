package cl.duoc.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datos que envía la app para crear una cuenta. Un "record" es una clase solo de datos (sin setters).
// El rol NO viene de la app: toda cuenta nueva es CLIENTE (solo un administrador puede cambiarlo).
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String correo,

        // Opcional: vacío o entre 8 y 12 dígitos (puede empezar con +)
        @Pattern(regexp = "^$|^\\+?\\d{8,12}$", message = "El teléfono debe tener entre 8 y 12 dígitos")
        String telefono,

        @NotBlank(message = "La clave es obligatoria")
        @Size(min = 6, message = "La clave debe tener al menos 6 caracteres")
        String clave,

        @NotBlank(message = "La respuesta de seguridad es obligatoria")
        String respuestaSeguridad
) {
}
