package cl.duoc.nastyshoes.pedidos.client;

import cl.duoc.nastyshoes.pedidos.exception.RecursoNoEncontradoException;
import cl.duoc.nastyshoes.pedidos.exception.ServicioNoDisponibleException;
import cl.duoc.nastyshoes.pedidos.exception.StockInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProductoClientTest {

    private static final String URL = "http://productos.test/api/productos/1/descontar-stock";

    private MockRestServiceServer server;
    private ProductoClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new ProductoClient(builder, "http://productos.test");
    }

    @Test
    void descontarStockLlamaAlMicroservicioDeProductos() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().json("{\"cantidad\":2}"))
                .andRespond(withSuccess());

        assertThatCode(() -> client.descontarStock(1L, 2)).doesNotThrowAnyException();
        server.verify();
    }

    @Test
    void traduceConflictoEnStockInsuficiente() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.CONFLICT));

        assertThatThrownBy(() -> client.descontarStock(1L, 2)).isInstanceOf(StockInsuficienteException.class);
    }

    @Test
    void traduceNotFoundEnRecursoNoEncontrado() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.descontarStock(1L, 2)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void traduceErroresDelServidorEnServicioNoDisponible() {
        server.expect(requestTo(URL)).andRespond(withServerError());

        assertThatThrownBy(() -> client.descontarStock(1L, 2)).isInstanceOf(ServicioNoDisponibleException.class);
    }
}
