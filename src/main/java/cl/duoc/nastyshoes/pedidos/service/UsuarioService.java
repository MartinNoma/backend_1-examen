package cl.duoc.nastyshoes.pedidos.service;

import cl.duoc.nastyshoes.pedidos.dto.LoginRequest;
import cl.duoc.nastyshoes.pedidos.dto.RegistroRequest;
import cl.duoc.nastyshoes.pedidos.dto.UsuarioResponse;
import cl.duoc.nastyshoes.pedidos.exception.CorreoDuplicadoException;
import cl.duoc.nastyshoes.pedidos.exception.CredencialesInvalidasException;
import cl.duoc.nastyshoes.pedidos.model.Usuario;
import cl.duoc.nastyshoes.pedidos.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    public static final String ROL_CLIENTE = "cliente";

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new CorreoDuplicadoException("Ese correo ya está registrado.");
        }
        String phone = request.phone() == null ? "" : request.phone().trim();
        Usuario usuario = new Usuario(request.name().trim(), email, phone,
                passwordEncoder.encode(request.password()), ROL_CLIENTE);
        return UsuarioResponse.from(repository.save(usuario));
    }

    public UsuarioResponse login(LoginRequest request) {
        return repository.findByEmailIgnoreCase(request.email().trim())
                .filter(usuario -> passwordEncoder.matches(request.password(), usuario.getPassword()))
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos."));
    }
}
