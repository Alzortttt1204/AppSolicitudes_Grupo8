package cl.duoc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos para recuperar la clave: correo + respuesta a la pregunta de seguridad + clave nueva
public record RecuperarRequest(
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "La respuesta de seguridad es obligatoria")
        String respuestaSeguridad,

        @NotBlank(message = "La clave nueva es obligatoria")
        @Size(min = 6, message = "La clave debe tener al menos 6 caracteres")
        String nuevaClave
) {
}
