package cl.duoc.nastyshoes.pedidos.config;

import cl.duoc.nastyshoes.pedidos.model.Usuario;
import cl.duoc.nastyshoes.pedidos.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @Test
    void passwordConfigEntregaBCrypt() {
        assertThat(new PasswordConfig().passwordEncoder()).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    void creaElAdministradorSiNoExiste() {
        when(repository.existsByEmailIgnoreCase(DataInitializer.ADMIN_EMAIL)).thenReturn(false);

        new DataInitializer(repository, passwordEncoder).run();

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("admin");
        assertThat(passwordEncoder.matches("admin123", captor.getValue().getPassword())).isTrue();
    }

    @Test
    void noDuplicaElAdministrador() {
        when(repository.existsByEmailIgnoreCase(DataInitializer.ADMIN_EMAIL)).thenReturn(true);

        new DataInitializer(repository, passwordEncoder).run();

        verify(repository, never()).save(any());
    }
}
