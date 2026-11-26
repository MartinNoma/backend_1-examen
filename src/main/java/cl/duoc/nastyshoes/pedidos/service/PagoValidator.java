package cl.duoc.nastyshoes.pedidos.service;

import cl.duoc.nastyshoes.pedidos.dto.PagoRequest;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** Pago simulado (R.8): solo valida el formato de la tarjeta, igual que hacía el frontend. */
@Component
public class PagoValidator {

    public Map<String, String> validar(PagoRequest pago) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (!texto(pago.cardNumber()).matches("\\d{16}")) {
            errores.put("cardNumber", "La tarjeta debe tener 16 dígitos.");
        }
        if (!texto(pago.cardExpiry()).matches("(0[1-9]|1[0-2])/\\d{2}")) {
            errores.put("cardExpiry", "Usa el formato MM/AA.");
        }
        if (!texto(pago.cardCvv()).matches("\\d{3}")) {
            errores.put("cardCvv", "El CVV debe tener 3 dígitos.");
        }
        return errores;
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
