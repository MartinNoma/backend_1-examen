package cl.duoc.nastyshoes.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(
        @NotBlank(message = "Debes iniciar sesión para comprar.") @Email(message = "Correo inválido.") String userEmail,
        @NotEmpty(message = "El carrito está vacío.") List<@Valid ItemRequest> items,
        @NotNull(message = "Faltan los datos de despacho.") @Valid EnvioRequest shipping,
        @NotNull(message = "Faltan los datos de pago.") PagoRequest payment
) {
}
