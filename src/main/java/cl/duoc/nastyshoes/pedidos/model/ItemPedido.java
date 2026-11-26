package cl.duoc.nastyshoes.pedidos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ItemPedido {

    @Column(name = "producto_id", nullable = false)
    private Long productId;

    @Column(name = "nombre", nullable = false)
    private String name;

    @Column(name = "talla", nullable = false)
    private Integer size;

    @Column(name = "cantidad", nullable = false)
    private Integer qty;

    @Column(name = "precio", nullable = false)
    private Integer price;

    public ItemPedido() {
    }

    public ItemPedido(Long productId, String name, Integer size, Integer qty, Integer price) {
        this.productId = productId;
        this.name = name;
        this.size = size;
        this.qty = qty;
        this.price = price;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
}
