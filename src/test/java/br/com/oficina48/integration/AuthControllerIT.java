package br.com.oficina48.integration;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores
        usuarioRepository.listarTodos().forEach(u -> usuarioRepository.deletar(u.getId()));
    }

//    @Test
//    @DisplayName("Deve fazer login com sucesso e retornar token")
//    void deveFazerLoginComSucesso() throws Exception {
//        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
//        usuario.setSenha(passwordEncoder.encode("senha123"));
//        usuario = usuarioRepository.salvar(usuario);
//
//        String loginRequest = """
//            {
//                "email": "teste@email.com",
//                "senha": "senha123"
//            }
//            """;
//
//        mockMvc.perform(post("/auth/login")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(loginRequest))
//                .andDo(MockMvcResultHandlers.print())
//                .andExpect(status().isOk())
//                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
//                .andExpect(jsonPath("$.token").exists())
//                .andExpect(jsonPath("$.token").isString());
//    }

    @Test
    @DisplayName("Deve retornar erro ao tentar login com senha incorreta")
    void deveRetornarErroLoginSenhaIncorreta() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario.setSenha(passwordEncoder.encode("senha123"));
        usuario = usuarioRepository.salvar(usuario);

        String loginRequest = """
            {
                "email": "teste@email.com",
                "senha": "senha_errada"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve retornar erro ao tentar login com email não cadastrado")
    void deveRetornarErroLoginEmailNaoCadastrado() throws Exception {
        String loginRequest = """
            {
                "email": "nao_existe@email.com",
                "senha": "senha123"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve retornar erro ao tentar login com dados inválidos")
    void deveRetornarErroLoginDadosInvalidos() throws Exception {
        String loginRequest = """
            {
                "email": "",
                "senha": ""
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }
}
