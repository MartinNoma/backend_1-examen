package cl.duoc.nastyshoes.pedidos.service;

import cl.duoc.nastyshoes.pedidos.dto.PagoRequest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PagoValidatorTest {

    private final PagoValidator validator = new PagoValidator();

    @Test
    void aceptaUnaTarjetaValida() {
        assertThat(validator.validar(new PagoRequest("1234567890123456", "08/27", "123"))).isEmpty();
    }

    @Test
    void aceptaDatosConEspaciosAlrededor() {
        assertThat(validator.validar(new PagoRequest(" 1234567890123456 ", " 12/30 ", " 999 "))).isEmpty();
    }

    @Test
    void rechazaDatosConFormatoIncorrecto() {
        Map<String, String> errores = validator.validar(new PagoRequest("1234", "13/27", "12"));

        assertThat(errores).containsOnlyKeys("cardNumber", "cardExpiry", "cardCvv");
        assertThat(errores.get("cardNumber")).isEqualTo("La tarjeta debe tener 16 dígitos.");
    }

    @Test
    void rechazaDatosVacios() {
        assertThat(validator.validar(new PagoRequest(null, null, null))).hasSize(3);
    }
}
