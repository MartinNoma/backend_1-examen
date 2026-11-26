package cl.duoc.nastyshoes.pedidos.config;

import cl.duoc.nastyshoes.pedidos.model.Usuario;
import cl.duoc.nastyshoes.pedidos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea la cuenta de administrador de prueba (admin@nastyshoes.cl / admin123) si no existe. */
@Component
public class DataInitializer implements CommandLineRunner {

    static final String ADMIN_EMAIL = "admin@nastyshoes.cl";

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (repository.existsByEmailIgnoreCase(ADMIN_EMAIL)) {
            return;
        }
        repository.save(new Usuario("Administrador", ADMIN_EMAIL, "+56 9 0000 0000",
                passwordEncoder.encode("admin123"), "admin"));
    }
}
