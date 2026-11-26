package cl.duoc.nastyshoes.pedidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnvioRequest(
        @NotBlank(message = "Ingresa una dirección válida.") @Size(min = 5, message = "Ingresa una dirección válida.") String address,
        @NotBlank(message = "Ingresa tu comuna o ciudad.") String city,
        @NotBlank(message = "Ingresa un teléfono válido.") String phone
) {
}
