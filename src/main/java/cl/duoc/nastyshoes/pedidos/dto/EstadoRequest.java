package cl.duoc.nastyshoes.pedidos.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoRequest(@NotBlank(message = "Indica el nuevo estado.") String status) {
}
