package cl.duoc.nastyshoes.pedidos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class DatosEnvio {

    @Column(name = "direccion_envio")
    private String address;

    @Column(name = "comuna_envio")
    private String city;

    @Column(name = "telefono_envio")
    private String phone;

    public DatosEnvio() {
    }

    public DatosEnvio(String address, String city, String phone) {
        this.address = address;
        this.city = city;
        this.phone = phone;
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
