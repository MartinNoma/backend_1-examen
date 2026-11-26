package cl.duoc.nastyshoes.pedidos.controller;

import cl.duoc.nastyshoes.pedidos.dto.PedidoRequest;
import cl.duoc.nastyshoes.pedidos.exception.PagoInvalidoException;
import cl.duoc.nastyshoes.pedidos.exception.RecursoNoEncontradoException;
import cl.duoc.nastyshoes.pedidos.exception.ServicioNoDisponibleException;
import cl.duoc.nastyshoes.pedidos.exception.StockInsuficienteException;
import cl.duoc.nastyshoes.pedidos.model.DatosEnvio;
import cl.duoc.nastyshoes.pedidos.model.ItemPedido;
import cl.duoc.nastyshoes.pedidos.model.Pedido;
import cl.duoc.nastyshoes.pedidos.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
class PedidoControllerTest {

    private static final String PEDIDO_JSON = """
            {"userEmail":"ana@correo.com",
             "items":[{"productId":1,"name":"Sk8-Hi","size":40,"qty":1,"price":49990}],
             "shipping":{"address":"Av. Siempre Viva 123","city":"Santiago","phone":"+56912345678"},
             "payment":{"cardNumber":"1234567890123456","cardExpiry":"08/27","cardCvv":"123"}}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService service;

    private Pedido pedido;

    @BeforeEach
    void setUp() {
        pedido = new Pedido();
        pedido.setId(1001L);
        pedido.setUserEmail("ana@correo.com");
        pedido.setItems(List.of(new ItemPedido(1L, "Sk8-Hi", 40, 1, 49990)));
        pedido.setShipping(new DatosEnvio("Av. Siempre Viva 123", "Santiago", "+56912345678"));
        pedido.setTotal(49990);
        pedido.setStatus("pagado");
        pedido.setCreatedAt(LocalDateTime.of(2026, 11, 20, 18, 0));
    }

    @Test
    void crearDevuelve201ConElPedido() throws Exception {
        when(service.crear(any(PedidoRequest.class))).thenReturn(pedido);

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1001))
                .andExpect(jsonPath("$.status").value("pagado"))
                .andExpect(jsonPath("$.items[0].qty").value(1))
                .andExpect(jsonPath("$.shipping.city").value("Santiago"))
                .andExpect(jsonPath("$.createdAt").value("2026-11-20T18:00:00"));
    }

    @Test
    void crearDevuelve400SiElCarritoEstaVacio() throws Exception {
        String sinItems = """
                {"userEmail":"ana@correo.com","items":[],
                 "shipping":{"address":"Av. Siempre Viva 123","city":"Santiago","phone":"+56912345678"},
                 "payment":{"cardNumber":"1234567890123456","cardExpiry":"08/27","cardCvv":"123"}}
                """;

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(sinItems))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El carrito está vacío."));
    }

    @Test
    void crearDevuelve400ConDetallesSiElPagoEsInvalido() throws Exception {
        when(service.crear(any(PedidoRequest.class)))
                .thenThrow(new PagoInvalidoException(Map.of("cardCvv", "El CVV debe tener 3 dígitos.")));

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.cardCvv").value("El CVV debe tener 3 dígitos."));
    }

    @Test
    void crearDevuelve409SinStock() throws Exception {
        when(service.crear(any(PedidoRequest.class))).thenThrow(new StockInsuficienteException("No hay stock suficiente del producto 1."));

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void crearDevuelve503SiProductosNoResponde() throws Exception {
        when(service.crear(any(PedidoRequest.class))).thenThrow(new ServicioNoDisponibleException("No disponible"));

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO_JSON))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void listarSinCorreoDevuelveTodos() throws Exception {
        when(service.listarTodos()).thenReturn(List.of(pedido));

        mockMvc.perform(get("/api/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userEmail").value("ana@correo.com"));
    }

    @Test
    void listarConCorreoVacioDevuelveTodos() throws Exception {
        when(service.listarTodos()).thenReturn(List.of());

        mockMvc.perform(get("/api/pedidos").param("email", " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void listarConCorreoFiltraPorCliente() throws Exception {
        when(service.listarPorUsuario("ana@correo.com")).thenReturn(List.of(pedido));

        mockMvc.perform(get("/api/pedidos").param("email", "ana@correo.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1001));
    }

    @Test
    void actualizarEstadoDevuelveElPedido() throws Exception {
        pedido.setStatus("enviado");
        when(service.actualizarEstado(1001L, "enviado")).thenReturn(pedido);

        mockMvc.perform(patch("/api/pedidos/1001/estado").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"enviado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("enviado"));
    }

    @Test
    void actualizarEstadoDevuelve400ConEstadoInvalido() throws Exception {
        when(service.actualizarEstado(1001L, "perdido")).thenThrow(new IllegalArgumentException("Estado no válido."));

        mockMvc.perform(patch("/api/pedidos/1001/estado").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"perdido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Estado no válido."));
    }

    @Test
    void actualizarEstadoDevuelve404SiNoExiste() throws Exception {
        when(service.actualizarEstado(9L, "enviado")).thenThrow(new RecursoNoEncontradoException("No existe el pedido N° 9."));

        mockMvc.perform(patch("/api/pedidos/9/estado").contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"enviado\"}"))
                .andExpect(status().isNotFound());
    }
}
