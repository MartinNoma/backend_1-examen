package cl.duoc.nastyshoes.pedidos.controller;

import cl.duoc.nastyshoes.pedidos.dto.LoginRequest;
import cl.duoc.nastyshoes.pedidos.dto.RegistroRequest;
import cl.duoc.nastyshoes.pedidos.dto.UsuarioResponse;
import cl.duoc.nastyshoes.pedidos.exception.CorreoDuplicadoException;
import cl.duoc.nastyshoes.pedidos.exception.CredencialesInvalidasException;
import cl.duoc.nastyshoes.pedidos.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService service;

    @Test
    void registroDevuelve201SinContrasena() throws Exception {
        when(service.registrar(any(RegistroRequest.class)))
                .thenReturn(new UsuarioResponse(2L, "Ana", "ana@correo.com", "", "cliente"));

        mockMvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"ana@correo.com\",\"phone\":\"\",\"password\":\"secreta1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("cliente"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void registroValidaLaContrasena() throws Exception {
        mockMvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"ana@correo.com\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La contraseña debe tener al menos 6 caracteres."));
    }

    @Test
    void registroDevuelve409SiElCorreoExiste() throws Exception {
        when(service.registrar(any(RegistroRequest.class))).thenThrow(new CorreoDuplicadoException("Ese correo ya está registrado."));

        mockMvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"email\":\"admin@nastyshoes.cl\",\"password\":\"secreta1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Ese correo ya está registrado."));
    }

    @Test
    void loginDevuelveElUsuario() throws Exception {
        when(service.login(any(LoginRequest.class)))
                .thenReturn(new UsuarioResponse(1L, "Administrador", "admin@nastyshoes.cl", "", "admin"));

        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@nastyshoes.cl\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Administrador"));
    }

    @Test
    void loginDevuelve401ConCredencialesMalas() throws Exception {
        when(service.login(any(LoginRequest.class))).thenThrow(new CredencialesInvalidasException("Correo o contraseña incorrectos."));

        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@a.com\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Correo o contraseña incorrectos."));
    }

    @Test
    void permiteLlamadasDesdeElFrontend() throws Exception {
        mockMvc.perform(options("/api/usuarios/login")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"));
    }
}
