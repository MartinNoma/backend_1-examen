package cl.duoc.nastyshoes.pedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ItemRequest(
        @NotNull(message = "Falta el producto.") Long productId,
        @NotBlank(message = "Falta el nombre del producto.") String name,
        @NotNull(message = "Falta la talla.") Integer size,
        @NotNull(message = "Falta la cantidad.") @Min(value = 1, message = "La cantidad debe ser al menos 1.") Integer qty,
        @NotNull(message = "Falta el precio.") @Min(value = 0, message = "El precio no puede ser negativo.") Integer price
) {
}
