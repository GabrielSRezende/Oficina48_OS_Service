package br.com.oficina48.integration;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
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
class ServicoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private ServicoRepository servicoRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores
        servicoRepository.findAll().forEach(s -> servicoRepository.deleteById(s.getId()));
    }

    @Test
    @DisplayName("Deve criar um novo serviço com sucesso")
    void deveCriarServico() throws Exception {
        String servicoRequest = """
            {
                "nome": "Troca de Óleo",
                "descricao": "Troca de óleo do motor com filtro",
                "precoBase": 89.90
            }
            """;

        mockMvc.perform(post("/servicos/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(servicoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Troca de Óleo"))
                .andExpect(jsonPath("$.descricao").value("Troca de óleo do motor com filtro"))
                .andExpect(jsonPath("$.precoBase").value(89.90));

        final var servicos = servicoRepository.findAll();
        assertEquals(1, servicos.size(), "Deveria haver exatamente um serviço no repositório");
    }

    @Test
    @DisplayName("Deve listar todos os serviços")
    void deveListarServicos() throws Exception {
        Servico servico1 = new Servico("Troca de Óleo", "Troca de óleo do motor", new BigDecimal(89.90));
        servico1 = servicoRepository.save(servico1);

        Servico servico2 = new Servico("Alinhamento", "Alinhamento de direção", new BigDecimal(120.00));
        servico2 = servicoRepository.save(servico2);

        mockMvc.perform(get("/servicos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Deve atualizar um serviço existente")
    void deveAtualizarServico() throws Exception {
        Servico servico = new Servico("Troca de Óleo", "Troca de óleo do motor", new BigDecimal(89.90));
        servico = servicoRepository.save(servico);

        String servicoUpdateRequest = """
            {
                "nome": "Troca de Óleo Premium",
                "descricao": "Troca de óleo sintético com filtro premium",
                "precoBase": 120.00
            }
            """;

        mockMvc.perform(put("/servicos/{id}", servico.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(servicoUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(servico.getId()))
                .andExpect(jsonPath("$.nome").value("Troca de Óleo Premium"))
                .andExpect(jsonPath("$.descricao").value("Troca de óleo sintético com filtro premium"))
                .andExpect(jsonPath("$.precoBase").value(120.00));
    }

    @Test
    @DisplayName("Deve deletar um serviço existente")
    void deveDeletarServico() throws Exception {
        Servico servico = new Servico("Troca de Óleo", "Troca de óleo do motor", new BigDecimal(89.90));
        servico = servicoRepository.save(servico);

        mockMvc.perform(delete("/servicos/{id}", servico.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        final var servicos = servicoRepository.findAll();
        assertEquals(0, servicos.size(), "Não deveria haver serviços no repositório após deleção");
    }

    @Test
    @DisplayName("Deve retornar erro ao criar serviço com dados inválidos")
    void deveRetornarErroCriarServicoDadosInvalidos() throws Exception {
        String servicoRequest = """
            {
                "nome": "",
                "descricao": "",
                "precoBase": -1
            }
            """;

        mockMvc.perform(post("/servicos/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(servicoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve retornar 403 ao tentar acessar sem autenticação")
    void deveRetornar403SemAutenticacao() throws Exception {
        mockMvc.perform(get("/servicos"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve criar serviço com nome duplicado (sem validação)")
    void deveCriarServicoComNomeDuplicado() throws Exception {
        Servico servicoExistente = new Servico("Troca de Óleo", "Descrição existente", new BigDecimal(89.90));
        servicoRepository.save(servicoExistente);

        String servicoRequest = """
            {
                "nome": "Troca de Óleo",
                "descricao": "Nova descrição",
                "precoBase": 100.00
            }
            """;

        mockMvc.perform(post("/servicos/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(servicoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }
}
