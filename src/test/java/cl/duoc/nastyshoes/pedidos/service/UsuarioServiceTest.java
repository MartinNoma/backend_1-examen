package cl.duoc.nastyshoes.pedidos.service;

import cl.duoc.nastyshoes.pedidos.dto.LoginRequest;
import cl.duoc.nastyshoes.pedidos.dto.RegistroRequest;
import cl.duoc.nastyshoes.pedidos.dto.UsuarioResponse;
import cl.duoc.nastyshoes.pedidos.exception.CorreoDuplicadoException;
import cl.duoc.nastyshoes.pedidos.exception.CredencialesInvalidasException;
import cl.duoc.nastyshoes.pedidos.model.Usuario;
import cl.duoc.nastyshoes.pedidos.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, passwordEncoder);
    }

    @Test
    void registrarCreaUnClienteConLaContrasenaCifrada() {
        when(repository.existsByEmailIgnoreCase("ana@correo.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(2L);
            return usuario;
        });

        UsuarioResponse response = service.registrar(new RegistroRequest(" Ana ", " ANA@correo.com ", " +56911112222 ", "secreta1"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        Usuario guardado = captor.getValue();
        assertThat(guardado.getPassword()).isNotEqualTo("secreta1");
        assertThat(passwordEncoder.matches("secreta1", guardado.getPassword())).isTrue();
        assertThat(response).isEqualTo(new UsuarioResponse(2L, "Ana", "ana@correo.com", "+56911112222", "cliente"));
    }

    @Test
    void registrarAceptaTelefonoVacio() {
        when(repository.existsByEmailIgnoreCase("luis@correo.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse response = service.registrar(new RegistroRequest("Luis", "luis@correo.com", null, "secreta1"));

        assertThat(response.phone()).isEmpty();
    }

    @Test
    void registrarRechazaCorreoDuplicado() {
        when(repository.existsByEmailIgnoreCase("admin@nastyshoes.cl")).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(new RegistroRequest("Otro", "admin@nastyshoes.cl", "", "secreta1")))
                .isInstanceOf(CorreoDuplicadoException.class)
                .hasMessage("Ese correo ya está registrado.");
        verify(repository, never()).save(any());
    }

    @Test
    void loginDevuelveElUsuarioSinContrasena() {
        Usuario admin = new Usuario("Administrador", "admin@nastyshoes.cl", "", passwordEncoder.encode("admin123"), "admin");
        admin.setId(1L);
        when(repository.findByEmailIgnoreCase("admin@nastyshoes.cl")).thenReturn(Optional.of(admin));

        UsuarioResponse response = service.login(new LoginRequest(" admin@nastyshoes.cl ", "admin123"));

        assertThat(response.role()).isEqualTo("admin");
        assertThat(response.name()).isEqualTo("Administrador");
    }

    @Test
    void loginFallaConContrasenaIncorrecta() {
        Usuario admin = new Usuario("Administrador", "admin@nastyshoes.cl", "", passwordEncoder.encode("admin123"), "admin");
        when(repository.findByEmailIgnoreCase("admin@nastyshoes.cl")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.login(new LoginRequest("admin@nastyshoes.cl", "otra")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void loginFallaSiElCorreoNoExiste() {
        when(repository.findByEmailIgnoreCase("nadie@correo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nadie@correo.com", "123456")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos.");
    }
}
