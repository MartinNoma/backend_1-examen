package cl.duoc.nastyshoes.pedidos.controller;

import cl.duoc.nastyshoes.pedidos.dto.EstadoRequest;
import cl.duoc.nastyshoes.pedidos.dto.PedidoRequest;
import cl.duoc.nastyshoes.pedidos.model.Pedido;
import cl.duoc.nastyshoes.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Pedido> crear(@Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    /** Sin parámetro: todos los pedidos (panel admin). Con ?email=: los pedidos de ese cliente. */
    @GetMapping
    public List<Pedido> listar(@RequestParam(required = false) String email) {
        if (email == null || email.isBlank()) {
            return service.listarTodos();
        }
        return service.listarPorUsuario(email);
    }

    @PatchMapping("/{id}/estado")
    public Pedido actualizarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        return service.actualizarEstado(id, request.status());
    }
}
