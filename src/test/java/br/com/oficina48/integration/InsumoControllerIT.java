package br.com.oficina48.integration;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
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
class InsumoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private InsumoRepository insumoRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    @Test
    @Transactional
    @DisplayName("Deve criar um novo insumo com sucesso")
    void deveCriarInsumo() throws Exception {
        String insumoRequest = """
            {
                "nome": "Óleo de Motor 5W30",
                "unidade": "L",
                "precoUnitario": 45.90,
                "quantidadeEstoque": 100
            }
            """;

        mockMvc.perform(post("/insumos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(insumoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Óleo de Motor 5W30"))
                .andExpect(jsonPath("$.unidade").value("L"))
                .andExpect(jsonPath("$.precoUnitario").value(45.90))
                .andExpect(jsonPath("$.quantidadeEstoque").value(100));

        final var insumos = insumoRepository.listarTodos();
        assertEquals(1, insumos.size(), "Deveria haver exatamente um insumo no repositório");
    }

    @Test
    @Transactional
    @DisplayName("Deve listar todos os insumos")
    void deveListarInsumos() throws Exception {
        Insumo insumo1 = new Insumo("Óleo de Motor", "L", new BigDecimal("45.90"), new BigDecimal("100"));
        insumo1 = insumoRepository.salvar(insumo1);

        Insumo insumo2 = new Insumo("Graxa", "KG", new BigDecimal("25.50"), new BigDecimal("50"));
        insumo2 = insumoRepository.salvar(insumo2);

        mockMvc.perform(get("/insumos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Transactional
    @DisplayName("Deve buscar insumo por ID")
    void deveBuscarInsumoPorId() throws Exception {
        Insumo insumo = new Insumo("Óleo de Motor", "L", new BigDecimal("45.90"), new BigDecimal("100"));
        insumo = insumoRepository.salvar(insumo);

        mockMvc.perform(get("/insumos/{id}", insumo.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(insumo.getId()))
                .andExpect(jsonPath("$.nome").value("Óleo de Motor"))
                .andExpect(jsonPath("$.precoUnitario").value(45.90))
                .andExpect(jsonPath("$.quantidadeEstoque").value(100))
                .andExpect(jsonPath("$.unidade").value("L"));
    }

    @Test
    @Transactional
    @DisplayName("Deve atualizar um insumo existente")
    void deveAtualizarInsumo() throws Exception {
        Insumo insumo = new Insumo("Óleo de Motor", "L", new BigDecimal("45.90"), new BigDecimal("100"));
        insumo = insumoRepository.salvar(insumo);

        String insumoUpdateRequest = """
            {
                "nome": "Óleo de Motor 10W40",
                "unidade": "L",
                "precoUnitario": 38.90,
                "quantidadeEstoque": 80
            }
            """;

        mockMvc.perform(put("/insumos/{id}", insumo.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(insumoUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(insumo.getId()))
                .andExpect(jsonPath("$.nome").value("Óleo de Motor 10W40"))
                .andExpect(jsonPath("$.unidade").value("L"))
                .andExpect(jsonPath("$.precoUnitario").value(38.90))
                .andExpect(jsonPath("$.quantidadeEstoque").value(80));
    }

    @Test
    @Transactional
    @DisplayName("Deve deletar um insumo existente")
    void deveDeletarInsumo() throws Exception {
        Insumo insumo = new Insumo("Óleo de Motor", "L", new BigDecimal("45.90"), new BigDecimal("100"));
        insumo = insumoRepository.salvar(insumo);

        mockMvc.perform(delete("/insumos/{id}", insumo.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        final var insumos = insumoRepository.listarTodos();
        assertEquals(0, insumos.size(), "Não deveria haver insumos no repositório após deleção");
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar insumo por ID inexistente")
    void deveRetornar404BuscarInsumoInexistente() throws Exception {
        mockMvc.perform(get("/insumos/999")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar erro ao criar insumo com dados inválidos")
    void deveRetornarErroCriarInsumoDadosInvalidos() throws Exception {
        String insumoRequest = """
            {
                "nome": "",
                "unidade": "",
                "precoUnitario": -1,
                "quantidadeEstoque": -1
            }
            """;

        mockMvc.perform(post("/insumos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(insumoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve retornar 401 ao tentar acessar sem autenticação")
    void deveRetornar401SemAutenticacao() throws Exception {
        mockMvc.perform(get("/insumos"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @DisplayName("Deve retornar erro ao criar insumo com nome duplicado")
    void deveRetornarErroCriarInsumoNomeDuplicado() throws Exception {
        Insumo insumoExistente = new Insumo("Óleo de Motor", "L", new BigDecimal("45.90"), new BigDecimal("100"));
        insumoRepository.salvar(insumoExistente);

        String insumoRequest = """
            {
                "nome": "Óleo de Motor",
                "unidade": "L",
                "precoUnitario": 50.00,
                "quantidadeEstoque": 80
            }
            """;

        mockMvc.perform(post("/insumos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(insumoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isConflict());
    }
}
