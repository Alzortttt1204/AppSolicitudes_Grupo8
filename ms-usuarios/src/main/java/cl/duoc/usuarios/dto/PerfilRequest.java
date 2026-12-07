package cl.duoc.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Datos que el usuario puede cambiar en "Mi perfil" (el correo y el rol no se cambian aquí)
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Pattern(regexp = "^$|^\\+?\\d{8,12}$", message = "El teléfono debe tener entre 8 y 12 dígitos")
        String telefono
) {
}
