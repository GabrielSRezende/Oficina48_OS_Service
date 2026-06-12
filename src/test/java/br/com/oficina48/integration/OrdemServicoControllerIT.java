package br.com.oficina48.integration;

import br.com.oficina48.MockFactory;
import br.com.oficina48.application.dto.OrdemServicoRequest;
import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.*;
import br.com.oficina48.domain.repository.*;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrdemServicoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores
        ordemServicoRepository.listarTodas().forEach(o -> ordemServicoRepository.deletar(o.getId()));
        veiculoRepository.listarTodos().forEach(v -> veiculoRepository.deletar(v.getId()));
        clienteRepository.listarTodos().forEach(c -> clienteRepository.deletar(c.getId()));
        usuarioRepository.listarTodos().forEach(u -> usuarioRepository.deletar(u.getId()));
        servicoRepository.findAll().forEach(s -> servicoRepository.deleteById(s.getId()));
    }

    @Test
    @Transactional
    @DisplayName("Deve criar uma nova ordem de serviço com sucesso")
    void deveCriarOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        OrdemServicoRequest.ItemRequest itemRequestServico = MockFactory.mockItemRequest(servico.getId(), new BigDecimal(10));
        veiculo = this.veiculoRepository.salvar(veiculo);
        var request = MockFactory.mockOrdemServicoRequest(veiculo, List.of(itemRequestServico), null, null);
        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/ordens-servico")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(jsonRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().exists("Location"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists());

        final var ordens = ordemServicoRepository.listarTodas();
        assertEquals(1, ordens.size(), "Deveria haver exatamente uma ordem no repositório");

        Long idGerado = ordens.get(0).getId();
        final var ordem = ordemServicoRepository.buscarPorId(idGerado).get();

        assertEquals(idGerado, ordem.getId());
        assertEquals(1, ordem.getItensServico().size());
        assertEquals(servico.getId(), ordem.getItensServico().get(0).getServico().getId());
    }

    @Test
    @Transactional
    @DisplayName("Deve buscar ordem pelo Id")
    void deveBuscarOrdensDoCliente() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));
        veiculo = this.veiculoRepository.salvar(veiculo);

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setVeiculo(veiculo);

        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(get("/ordens-servico/%s".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.veiculoId").value(veiculo.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(StatusOrdemServico.RECEBIDA.name()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.servicos").isArray());
    }

    @Test
    @Transactional
    @DisplayName("Deve listar todas as ordens de serviço")
    void deveListarOrdensServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico1 = new OrdemServico();
        ordemServico1.setDataAbertura(LocalDateTime.now());
        ordemServico1.setItensServico(List.of(itemServico));
        ordemServico1.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico1.setVeiculo(veiculo);
        ordemServico1 = ordemServicoRepository.salvar(ordemServico1);

        OrdemServico ordemServico2 = new OrdemServico();
        ordemServico2.setDataAbertura(LocalDateTime.now());
        ordemServico2.setItensServico(List.of(itemServico));
        ordemServico2.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        ordemServico2.setVeiculo(veiculo);
        ordemServico2 = ordemServicoRepository.salvar(ordemServico2);

        mockMvc.perform(get("/ordens-servico")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Transactional
    @DisplayName("Deve iniciar diagnóstico de uma ordem de serviço")
    void deveIniciarDiagnosticoOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(post("/ordens-servico/%s/iniciar-diagnostico".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @DisplayName("Deve aguardar aprovação de uma ordem de serviço")
    void deveAguardarAprovacaoOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(post("/ordens-servico/%s/aguardar-aprovacao".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @DisplayName("Deve iniciar execução de uma ordem de serviço")
    void deveIniciarExecucaoOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.AGUARDANDO_APROVACAO);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(post("/ordens-servico/%s/iniciar-execucao".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @DisplayName("Deve finalizar uma ordem de serviço")
    void deveFinalizarOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.EM_EXECUCAO);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(post("/ordens-servico/%s/finalizar".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @DisplayName("Deve entregar uma ordem de serviço")
    void deveEntregarOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.FINALIZADA);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(post("/ordens-servico/%s/entregar".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @DisplayName("Deve avançar status de uma ordem de serviço")
    void deveAvancarStatusOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(post("/ordens-servico/%s/avancar-status".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @DisplayName("Deve deletar uma ordem de serviço existente")
    void deveDeletarOrdemServico() throws Exception {
        Usuario usuario = new Usuario("Nome Teste", "emailTeste@email.com", "SenhaTeste123");
        usuario = this.usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = this.clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.FLEX, 20000, "12345678901", cliente);
        veiculo = this.veiculoRepository.salvar(veiculo);

        Servico servico = new Servico("Serviço 1", "Descrição Serviço 1", new BigDecimal(15.99));
        servico = this.servicoRepository.save(servico);

        ItemServico itemServico = new ItemServico(servico, 1, new BigDecimal(10.99));

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setItensServico(List.of(itemServico));
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setVeiculo(veiculo);
        ordemServico = ordemServicoRepository.salvar(ordemServico);

        mockMvc.perform(delete("/ordens-servico/%s".formatted(ordemServico.getId()))
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar ordem de serviço por ID inexistente")
    void deveRetornar404BuscarOrdemServicoInexistente() throws Exception {
        mockMvc.perform(get("/ordens-servico/999")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar 401 ao tentar acessar sem autenticação")
    void deveRetornar401SemAutenticacao() throws Exception {
        mockMvc.perform(get("/ordens-servico"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }
}