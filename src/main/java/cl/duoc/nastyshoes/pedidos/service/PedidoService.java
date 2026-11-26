package cl.duoc.nastyshoes.pedidos.service;

import cl.duoc.nastyshoes.pedidos.client.ProductoClient;
import cl.duoc.nastyshoes.pedidos.dto.ItemRequest;
import cl.duoc.nastyshoes.pedidos.dto.PedidoRequest;
import cl.duoc.nastyshoes.pedidos.exception.PagoInvalidoException;
import cl.duoc.nastyshoes.pedidos.exception.RecursoNoEncontradoException;
import cl.duoc.nastyshoes.pedidos.model.DatosEnvio;
import cl.duoc.nastyshoes.pedidos.model.ItemPedido;
import cl.duoc.nastyshoes.pedidos.model.Pedido;
import cl.duoc.nastyshoes.pedidos.repository.PedidoRepository;
import cl.duoc.nastyshoes.pedidos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {

    public static final List<String> ESTADOS = List.of("pagado", "preparado", "enviado", "entregado");

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoClient productoClient;
    private final PagoValidator pagoValidator;

    public PedidoService(PedidoRepository pedidoRepository, UsuarioRepository usuarioRepository,
                         ProductoClient productoClient, PagoValidator pagoValidator) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoClient = productoClient;
        this.pagoValidator = pagoValidator;
    }

    /**
     * Valida el pago, verifica el usuario, descuenta el stock en productos-service
     * (comunicación entre microservicios) y guarda el pedido con estado "pagado".
     */
    public Pedido crear(PedidoRequest request) {
        Map<String, String> erroresPago = pagoValidator.validar(request.payment());
        if (!erroresPago.isEmpty()) {
            throw new PagoInvalidoException(erroresPago);
        }
        String email = request.userEmail().trim().toLowerCase();
        if (!usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RecursoNoEncontradoException("El usuario " + email + " no está registrado.");
        }

        for (ItemRequest item : request.items()) {
            productoClient.descontarStock(item.productId(), item.qty());
        }

        List<ItemPedido> items = request.items().stream()
                .map(item -> new ItemPedido(item.productId(), item.name(), item.size(), item.qty(), item.price()))
                .toList();
        int total = items.stream().mapToInt(item -> item.getPrice() * item.getQty()).sum();

        Pedido pedido = new Pedido();
        pedido.setUserEmail(email);
        pedido.setItems(items);
        pedido.setShipping(new DatosEnvio(request.shipping().address().trim(),
                request.shipping().city().trim(), request.shipping().phone().trim()));
        pedido.setTotal(total);
        pedido.setStatus(ESTADOS.get(0));
        pedido.setCreatedAt(LocalDateTime.now());
        return pedidoRepository.save(pedido);
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> listarPorUsuario(String email) {
        return pedidoRepository.findByUserEmailIgnoreCase(email.trim());
    }

    public Pedido actualizarEstado(Long id, String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado no válido. Usa: " + String.join(", ", ESTADOS) + ".");
        }
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el pedido N° " + id + "."));
        pedido.setStatus(estado);
        return pedidoRepository.save(pedido);
    }
}
