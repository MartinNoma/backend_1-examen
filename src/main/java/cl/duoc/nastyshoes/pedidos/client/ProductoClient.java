package cl.duoc.nastyshoes.pedidos.client;

import cl.duoc.nastyshoes.pedidos.exception.RecursoNoEncontradoException;
import cl.duoc.nastyshoes.pedidos.exception.ServicioNoDisponibleException;
import cl.duoc.nastyshoes.pedidos.exception.StockInsuficienteException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/** Cliente HTTP hacia productos-service (comunicación entre microservicios). */
@Component
public class ProductoClient {

    private final RestClient restClient;

    public ProductoClient(RestClient.Builder builder,
                          @Value("${productos.service.url:http://localhost:8081}") String productosUrl) {
        this.restClient = builder.baseUrl(productosUrl).build();
    }

    public void descontarStock(Long productoId, int cantidad) {
        try {
            restClient.put()
                    .uri("/api/productos/{id}/descontar-stock", productoId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict ex) {
            throw new StockInsuficienteException("No hay stock suficiente del producto " + productoId + ".");
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("El producto " + productoId + " ya no existe.");
        } catch (RestClientException ex) {
            throw new ServicioNoDisponibleException("El servicio de productos no está disponible. Intenta más tarde.");
        }
    }
}
