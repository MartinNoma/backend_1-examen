package cl.duoc.nastyshoes.pedidos.exception;

import java.util.Map;

public class PagoInvalidoException extends RuntimeException {

    private final Map<String, String> errores;

    public PagoInvalidoException(Map<String, String> errores) {
        super("El pago no pudo procesarse. Revisa los datos de tu tarjeta.");
        this.errores = Map.copyOf(errores);
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
