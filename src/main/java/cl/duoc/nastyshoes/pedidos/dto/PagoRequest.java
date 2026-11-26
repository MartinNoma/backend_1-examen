package cl.duoc.nastyshoes.pedidos.dto;

/** Datos de tarjeta del pago simulado. Solo se validan; no se guardan en la base de datos. */
public record PagoRequest(String cardNumber, String cardExpiry, String cardCvv) {
}
