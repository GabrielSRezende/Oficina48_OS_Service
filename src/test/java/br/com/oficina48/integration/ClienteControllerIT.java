package br.com.oficina48.integration;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.PerfilRepository;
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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ClienteControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores (mas manter usuários para evitar problemas de transação)
        clienteRepository.listarTodos().forEach(c -> {
            try {
                clienteRepository.deletar(c.getId());
            } catch (Exception e) {
                // Ignorar erros de deleção
            }
        });
    }

    @Test
    @DisplayName("Deve criar um novo cliente com sucesso")
    void deveCriarCliente() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        String clienteRequest = """
            {
                "nome": "João da Silva",
                "documento": "70488722500",
                "telefone": "11999999999",
                "usuarioId": %d
            }
            """.formatted(usuario.getId());

        mockMvc.perform(post("/clientes")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(clienteRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("João da Silva"))
                .andExpect(jsonPath("$.documento").value("70488722500"))
                .andExpect(jsonPath("$.telefone").value("11999999999"));

        final var clientes = clienteRepository.listarTodos();
        assertEquals(1, clientes.size(), "Deveria haver exatamente um cliente no repositório");
    }

    @Test
    @DisplayName("Deve listar todos os clientes")
    void deveListarClientes() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente1 = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente1.setUsuario(usuario);
        cliente1 = clienteRepository.salvar(cliente1);

        Cliente cliente2 = new Cliente("Maria Souza", "98765432100", "11888888888");
        cliente2.setUsuario(usuario);
        cliente2 = clienteRepository.salvar(cliente2);

        mockMvc.perform(get("/clientes")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Deve buscar cliente por ID")
    void deveBuscarClientePorId() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        mockMvc.perform(get("/clientes/{id}", cliente.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(cliente.getId()))
                .andExpect(jsonPath("$.nome").value("João da Silva"))
                .andExpect(jsonPath("$.documento").value("70488722500"));
    }

    @Test
    @DisplayName("Deve buscar cliente por documento")
    void deveBuscarClientePorDocumento() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        mockMvc.perform(get("/clientes/documento/{documento}", "70488722500")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(cliente.getId()))
                .andExpect(jsonPath("$.nome").value("João da Silva"))
                .andExpect(jsonPath("$.documento").value("70488722500"));
    }

    @Test
    @DisplayName("Deve atualizar um cliente existente")
    void deveAtualizarCliente() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        String clienteUpdateRequest = """
            {
                "nome": "João da Silva Atualizado",
                "documento": "70488722500",
                "telefone": "11777777777",
                "usuarioId": %d
            }
            """.formatted(usuario.getId());

        mockMvc.perform(put("/clientes/{id}", cliente.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(clienteUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cliente.getId()))
                .andExpect(jsonPath("$.nome").value("João da Silva Atualizado"))
                .andExpect(jsonPath("$.telefone").value("11777777777"));
    }

    @Test
    @DisplayName("Deve deletar um cliente existente")
    void deveDeletarCliente() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        mockMvc.perform(delete("/clientes/{id}", cliente.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        final var clientes = clienteRepository.listarTodos();
        assertEquals(0, clientes.size(), "Não deveria haver clientes no repositório após deleção");
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar cliente por ID inexistente")
    void deveRetornar404BuscarClienteInexistente() throws Exception {
        mockMvc.perform(get("/clientes/999")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar erro ao criar cliente com documento inválido")
    void deveRetornarErroCriarClienteDocumentoInvalido() throws Exception {
        String clienteRequest = """
            {
                "nome": "João da Silva",
                "documento": "123",
                "telefone": "11999999999"
            }
            """;

        mockMvc.perform(post("/clientes")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(clienteRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve retornar 403 ao tentar acessar sem autenticação")
    void deveRetornar403SemAutenticacao() throws Exception {
        mockMvc.perform(get("/clientes"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }
}
