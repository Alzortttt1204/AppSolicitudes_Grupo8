package cl.duoc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

// Datos para iniciar sesión
public record LoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "La clave es obligatoria")
        String clave
) {
}
