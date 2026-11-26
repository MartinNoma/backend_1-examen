package cl.duoc.nastyshoes.pedidos.repository;

import cl.duoc.nastyshoes.pedidos.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUserEmailIgnoreCase(String userEmail);
}
