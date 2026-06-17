package br.com.oficina48.integration;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PecaControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private PecaRepository pecaRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores
        pecaRepository.listarTodos().forEach(p -> pecaRepository.deletar(p.getId()));
    }

    @Test
    @Transactional
    @DisplayName("Deve criar uma nova peça com sucesso")
    void deveCriarPeca() throws Exception {
        String pecaRequest = """
            {
                "nome": "Filtro de Óleo",
                "codigoFabricante": "FO-001",
                "preco": 25.90,
                "quantidadeEstoque": 50
            }
            """;

        mockMvc.perform(post("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Filtro de Óleo"))
                .andExpect(jsonPath("$.codigoFabricante").value("FO-001"))
                .andExpect(jsonPath("$.preco").value(25.90))
                .andExpect(jsonPath("$.quantidadeEstoque").value(50));

        final var pecas = pecaRepository.listarTodos();
        assertEquals(1, pecas.size(), "Deveria haver exatamente uma peça no repositório");
    }

    @Test
    @Transactional
    @DisplayName("Deve listar todas as peças")
    void deveListarPecas() throws Exception {
        Peca peca1 = new Peca("Filtro de Óleo", "FO-001", new BigDecimal("25.90"), 50);
        peca1 = pecaRepository.salvar(peca1);

        Peca peca2 = new Peca("Pastilha de Freio", "PF-002", new BigDecimal("89.90"), 20);
        peca2 = pecaRepository.salvar(peca2);

        mockMvc.perform(get("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Transactional
    @DisplayName("Deve buscar peça por ID")
    void deveBuscarPecaPorId() throws Exception {
        Peca peca = new Peca("Filtro de Óleo", "FO-001", new BigDecimal("25.90"), 50);
        peca = pecaRepository.salvar(peca);

        mockMvc.perform(get("/pecas/{id}", peca.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(peca.getId()))
                .andExpect(jsonPath("$.nome").value("Filtro de Óleo"))
                .andExpect(jsonPath("$.preco").value(25.90))
                .andExpect(jsonPath("$.quantidadeEstoque").value(50));
    }

    @Test
    @Transactional
    @DisplayName("Deve atualizar uma peça existente")
    void deveAtualizarPeca() throws Exception {
        Peca peca = new Peca("Filtro de Óleo", "FO-001", new BigDecimal("25.90"), 50);
        peca = pecaRepository.salvar(peca);

        String pecaUpdateRequest = """
            {
                "nome": "Filtro de Óleo Premium",
                "codigoFabricante": "FO-001-P",
                "preco": 35.90,
                "quantidadeEstoque": 30
            }
            """;

        mockMvc.perform(put("/pecas/{id}", peca.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(peca.getId()))
                .andExpect(jsonPath("$.nome").value("Filtro de Óleo Premium"))
                .andExpect(jsonPath("$.codigoFabricante").value("FO-001-P"))
                .andExpect(jsonPath("$.preco").value(35.90))
                .andExpect(jsonPath("$.quantidadeEstoque").value(30));
    }

    @Test
    @Transactional
    @DisplayName("Deve deletar uma peça existente")
    void deveDeletarPeca() throws Exception {
        Peca peca = new Peca("Filtro de Óleo", "FO-001", new BigDecimal("25.90"), 50);
        peca = pecaRepository.salvar(peca);

        mockMvc.perform(delete("/pecas/{id}", peca.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        final var pecas = pecaRepository.listarTodos();
        assertEquals(0, pecas.size(), "Não deveria haver peças no repositório após deleção");
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar peça por ID inexistente")
    void deveRetornar404BuscarPecaInexistente() throws Exception {
        mockMvc.perform(get("/pecas/999")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar peça com dados inválidos (sem validação)")
    void deveCriarPecaComDadosInvalidos() throws Exception {
        String pecaRequest = """
            {
                "nome": "",
                "codigoFabricante": "",
                "preco": -1,
                "quantidadeEstoque": -1
            }
            """;

        mockMvc.perform(post("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Deve retornar 403 ao tentar acessar sem autenticação")
    void deveRetornar403SemAutenticacao() throws Exception {
        mockMvc.perform(get("/pecas"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar peça com código duplicado (sem validação)")
    void deveCriarPecaComCodigoDuplicado() throws Exception {
        Peca pecaExistente = new Peca("Filtro de Óleo", "FO-001", new BigDecimal("25.90"), 50);
        pecaRepository.salvar(pecaExistente);

        String pecaRequest = """
            {
                "nome": "Outro Filtro",
                "codigoFabricante": "FO-001",
                "preco": 30.00,
                "quantidadeEstoque": 25
            }
            """;

        mockMvc.perform(post("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }


    @Test
    @DisplayName("Deve retornar 403 ao tentar acessar sem permissão de admin")
    void deveRetornar403SemPermissaoAdmin() throws Exception {
        mockMvc.perform(get("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @DisplayName("Deve retornar 404 ao atualizar peça inexistente")
    void deveRetornar404AoAtualizarPecaInexistente() throws Exception {
        String pecaUpdateRequest = """
            {
                "nome": "Filtro de Óleo Premium",
                "codigoFabricante": "FO-001-P",
                "preco": 35.90,
                "quantidadeEstoque": 30
            }
            """;

        mockMvc.perform(put("/pecas/{id}", 9999)
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("Deve retornar 404 ao deletar peça inexistente")
    void deveRetornar404AoDeletarPecaInexistente() throws Exception {
        mockMvc.perform(delete("/pecas/{id}", 9999)
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar peça com nome vazio (sem validação)")
    void deveCriarPecaComNomeVazio() throws Exception {
        String pecaRequest = """
            {
                "nome": "",
                "codigoFabricante": "FO-001",
                "preco": 25.90,
                "quantidadeEstoque": 50
            }
            """;

        mockMvc.perform(post("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar peça com preço negativo (sem validação)")
    void deveCriarPecaComPrecoNegativo() throws Exception {
        String pecaRequest = """
            {
                "nome": "Filtro de Óleo",
                "codigoFabricante": "FO-001",
                "preco": -10.00,
                "quantidadeEstoque": 50
            }
            """;

        mockMvc.perform(post("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar peça com quantidade negativa (sem validação)")
    void deveCriarPecaComQuantidadeNegativa() throws Exception {
        String pecaRequest = """
            {
                "nome": "Filtro de Óleo",
                "codigoFabricante": "FO-001",
                "preco": 25.90,
                "quantidadeEstoque": -5
            }
            """;

        mockMvc.perform(post("/pecas")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(pecaRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }
}
