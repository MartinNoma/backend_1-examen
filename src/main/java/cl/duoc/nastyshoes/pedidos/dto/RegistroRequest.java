package cl.duoc.nastyshoes.pedidos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "Ingresa tu nombre completo.") @Size(min = 2, message = "Ingresa tu nombre completo.") String name,
        @NotBlank(message = "Ingresa un correo válido.") @Email(message = "Ingresa un correo válido.") String email,
        String phone,
        @NotBlank(message = "La contraseña debe tener al menos 6 caracteres.") @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres.") String password
) {
}
