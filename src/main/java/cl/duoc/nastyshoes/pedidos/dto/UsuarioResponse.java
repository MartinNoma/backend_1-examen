package cl.duoc.nastyshoes.pedidos.dto;

import cl.duoc.nastyshoes.pedidos.model.Usuario;

/** Lo que se devuelve al frontend: nunca incluye la contraseña. */
public record UsuarioResponse(Long id, String name, String email, String phone, String role) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getName(), usuario.getEmail(), usuario.getPhone(), usuario.getRole());
    }
}
