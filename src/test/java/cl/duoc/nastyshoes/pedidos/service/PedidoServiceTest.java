package cl.duoc.nastyshoes.pedidos.service;

import cl.duoc.nastyshoes.pedidos.client.ProductoClient;
import cl.duoc.nastyshoes.pedidos.dto.EnvioRequest;
import cl.duoc.nastyshoes.pedidos.dto.ItemRequest;
import cl.duoc.nastyshoes.pedidos.dto.PagoRequest;
import cl.duoc.nastyshoes.pedidos.dto.PedidoRequest;
import cl.duoc.nastyshoes.pedidos.exception.PagoInvalidoException;
import cl.duoc.nastyshoes.pedidos.exception.RecursoNoEncontradoException;
import cl.duoc.nastyshoes.pedidos.exception.StockInsuficienteException;
import cl.duoc.nastyshoes.pedidos.model.Pedido;
import cl.duoc.nastyshoes.pedidos.repository.PedidoRepository;
import cl.duoc.nastyshoes.pedidos.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoClient productoClient;

    private PedidoService service;

    private final EnvioRequest envio = new EnvioRequest(" Av. Siempre Viva 123 ", " Santiago ", " +56912345678 ");
    private final PagoRequest pagoValido = new PagoRequest("1234567890123456", "08/27", "123");

    @BeforeEach
    void setUp() {
        service = new PedidoService(pedidoRepository, usuarioRepository, productoClient, new PagoValidator());
    }

    private PedidoRequest request(PagoRequest pago) {
        List<ItemRequest> items = List.of(
                new ItemRequest(1L, "Sk8-Hi", 40, 2, 49990),
                new ItemRequest(2L, "530", 41, 1, 54990));
        return new PedidoRequest(" Ana@Correo.com ", items, envio, pago);
    }

    @Test
    void crearDescuentaStockCalculaElTotalYGuardaComoPagado() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@correo.com")).thenReturn(true);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido pedido = invocation.getArgument(0);
            pedido.setId(1001L);
            return pedido;
        });

        Pedido pedido = service.crear(request(pagoValido));

        verify(productoClient).descontarStock(1L, 2);
        verify(productoClient).descontarStock(2L, 1);
        assertThat(pedido.getId()).isEqualTo(1001L);
        assertThat(pedido.getUserEmail()).isEqualTo("ana@correo.com");
        assertThat(pedido.getTotal()).isEqualTo(49990 * 2 + 54990);
        assertThat(pedido.getStatus()).isEqualTo("pagado");
        assertThat(pedido.getCreatedAt()).isNotNull();
        assertThat(pedido.getItems()).hasSize(2);
        assertThat(pedido.getItems().get(0).getName()).isEqualTo("Sk8-Hi");
        assertThat(pedido.getItems().get(0).getSize()).isEqualTo(40);
        assertThat(pedido.getItems().get(0).getProductId()).isEqualTo(1L);
        assertThat(pedido.getShipping().getAddress()).isEqualTo("Av. Siempre Viva 123");
        assertThat(pedido.getShipping().getCity()).isEqualTo("Santiago");
        assertThat(pedido.getShipping().getPhone()).isEqualTo("+56912345678");
    }

    @Test
    void crearRechazaUnPagoInvalidoSinTocarElStock() {
        PagoRequest pagoMalo = new PagoRequest("1111", "99/99", "1");

        assertThatThrownBy(() -> service.crear(request(pagoMalo)))
                .isInstanceOf(PagoInvalidoException.class)
                .satisfies(ex -> assertThat(((PagoInvalidoException) ex).getErrores()).hasSize(3));
        verifyNoInteractions(productoClient, pedidoRepository);
    }

    @Test
    void crearRechazaUsuarioNoRegistrado() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@correo.com")).thenReturn(false);

        assertThatThrownBy(() -> service.crear(request(pagoValido)))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verifyNoInteractions(productoClient);
    }

    @Test
    void crearNoGuardaElPedidoSiNoHayStock() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@correo.com")).thenReturn(true);
        doThrow(new StockInsuficienteException("Sin stock")).when(productoClient).descontarStock(anyLong(), anyInt());

        assertThatThrownBy(() -> service.crear(request(pagoValido)))
                .isInstanceOf(StockInsuficienteException.class);
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void listarTodosDevuelveLosPedidos() {
        Pedido pedido = new Pedido();
        when(pedidoRepository.findAll()).thenReturn(List.of(pedido));

        assertThat(service.listarTodos()).containsExactly(pedido);
    }

    @Test
    void listarPorUsuarioFiltraPorCorreo() {
        Pedido pedido = new Pedido();
        when(pedidoRepository.findByUserEmailIgnoreCase("ana@correo.com")).thenReturn(List.of(pedido));

        assertThat(service.listarPorUsuario(" ana@correo.com ")).containsExactly(pedido);
    }

    @Test
    void actualizarEstadoCambiaElEstado() {
        Pedido pedido = new Pedido();
        pedido.setStatus("pagado");
        when(pedidoRepository.findById(1001L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        assertThat(service.actualizarEstado(1001L, "enviado").getStatus()).isEqualTo("enviado");
    }

    @Test
    void actualizarEstadoRechazaEstadosDesconocidos() {
        assertThatThrownBy(() -> service.actualizarEstado(1001L, "perdido"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pagado, preparado, enviado, entregado");
        verifyNoInteractions(pedidoRepository);
    }

    @Test
    void actualizarEstadoFallaSiElPedidoNoExiste() {
        when(pedidoRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizarEstado(5L, "enviado"))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
