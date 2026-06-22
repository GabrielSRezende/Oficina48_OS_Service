package br.com.oficina48.integration;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.ItemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrdemServicoControllerAdditionalIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @BeforeEach
    void setUp() {
        ordemServicoRepository.listarTodas().forEach(o -> ordemServicoRepository.deletar(o.getId()));
        veiculoRepository.listarTodos().forEach(v -> veiculoRepository.deletar(v.getId()));
        clienteRepository.listarTodos().forEach(c -> clienteRepository.deletar(c.getId()));
        usuarioRepository.listarTodos().forEach(u -> usuarioRepository.deletar(u.getId()));
        servicoRepository.findAll().forEach(s -> servicoRepository.deleteById(s.getId()));
    }

    @Test
    @DisplayName("Deve listar ordens ativas ordenadas")
    void deveListarOrdensAtivasOrdenadas() throws Exception {
        Usuario usuario = criarUsuario("admin@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");

        OrdemServico recebida = criarOrdem(veiculo, StatusOrdemServico.RECEBIDA);
        recebida.setDataAbertura(LocalDateTime.now().minusHours(3));
        ordemServicoRepository.salvar(recebida);

        OrdemServico execucao = criarOrdem(veiculo, StatusOrdemServico.EM_EXECUCAO);
        execucao.setDataAbertura(LocalDateTime.now().minusHours(2));
        ordemServicoRepository.salvar(execucao);

        OrdemServico finalizada = criarOrdem(veiculo, StatusOrdemServico.FINALIZADA);
        finalizada.setDataAbertura(LocalDateTime.now().minusHours(1));
        ordemServicoRepository.salvar(finalizada);

        mockMvc.perform(get("/ordens-servico/ativas-ordenadas")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value(StatusOrdemServico.EM_EXECUCAO.name()))
                .andExpect(jsonPath("$[1].status").value(StatusOrdemServico.RECEBIDA.name()));
    }

    @Test
    @DisplayName("Deve adicionar itens a ordem de servico")
    void deveAdicionarItensAOrdemDeServico() throws Exception {
        Usuario usuario = criarUsuario("admin@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");
        OrdemServico ordem = ordemServicoRepository.salvar(criarOrdem(veiculo, StatusOrdemServico.RECEBIDA));
        Servico servico = servicoRepository.save(new Servico("Alinhamento", "Alinhamento completo", new BigDecimal("120.00")));

        String request = """
                {
                  "tipo": "SERVICO",
                  "itens": [
                    { "id": %d, "quantidade": 2.0 }
                  ]
                }
                """.formatted(servico.getId());

        mockMvc.perform(post("/ordens-servico/{id}/itens", ordem.getId())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNoContent());

        OrdemServico atualizada = ordemServicoRepository.buscarPorId(ordem.getId()).orElseThrow();
        assertEquals(1, atualizada.getItensServico().size());
        assertEquals(2, atualizada.getItensServico().get(0).getQuantidade());
    }

    @Test
    @DisplayName("Deve editar ordem de servico")
    void deveEditarOrdemDeServico() throws Exception {
        Usuario usuario = criarUsuario("admin@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculoAtual = criarVeiculo(cliente, "BRA2E19");
        Veiculo novoVeiculo = criarVeiculo(cliente, "XYZ3F22");
        OrdemServico ordem = ordemServicoRepository.salvar(criarOrdem(veiculoAtual, StatusOrdemServico.RECEBIDA));
        Servico servico = servicoRepository.save(new Servico("Revisão", "Revisão geral", new BigDecimal("300.00")));

        String request = """
                {
                  "veiculoId": %d,
                  "observacoes": "OS atualizada",
                  "servicos": [{ "id": %d, "quantidade": 1 }],
                  "pecas": [],
                  "insumos": []
                }
                """.formatted(novoVeiculo.getId(), servico.getId());

        mockMvc.perform(put("/ordens-servico/{id}", ordem.getId())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.veiculoId").value(novoVeiculo.getId()))
                .andExpect(jsonPath("$.observacoes").value("OS atualizada"))
                .andExpect(jsonPath("$.servicos.length()").value(1));
    }

    @Test
    @DisplayName("Deve listar ordens do cliente autenticado")
    void deveListarOrdensDoClienteAutenticado() throws Exception {
        Usuario usuario = criarUsuario("cliente@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");

        OrdemServico emExecucao = criarOrdem(veiculo, StatusOrdemServico.EM_EXECUCAO);
        emExecucao.setDataAbertura(LocalDateTime.now().minusHours(2));
        ordemServicoRepository.salvar(emExecucao);

        OrdemServico recebida = criarOrdem(veiculo, StatusOrdemServico.RECEBIDA);
        recebida.setDataAbertura(LocalDateTime.now().minusHours(1));
        ordemServicoRepository.salvar(recebida);

        Usuario outroUsuario = criarUsuario("outro@teste.com");
        Cliente outroCliente = criarCliente(outroUsuario, "98765432100");
        Veiculo outroVeiculo = criarVeiculo(outroCliente, "ABC1D23");
        ordemServicoRepository.salvar(criarOrdem(outroVeiculo, StatusOrdemServico.RECEBIDA));
        ordemServicoRepository.salvar(criarOrdem(veiculo, StatusOrdemServico.FINALIZADA));

        mockMvc.perform(get("/ordens-servico/cliente")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.subject(usuario.getEmail()))
                                .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value(StatusOrdemServico.EM_EXECUCAO.name()))
                .andExpect(jsonPath("$[1].status").value(StatusOrdemServico.RECEBIDA.name()));
    }

    @Test
    @DisplayName("Deve buscar ordem especifica do cliente autenticado")
    void deveBuscarOrdemEspecificaDoClienteAutenticado() throws Exception {
        Usuario usuario = criarUsuario("cliente@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");
        OrdemServico ordem = ordemServicoRepository.salvar(criarOrdem(veiculo, StatusOrdemServico.RECEBIDA));

        mockMvc.perform(get("/ordens-servico/{id}/cliente", ordem.getId())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.subject(usuario.getEmail()))
                                .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ordem.getId()))
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.RECEBIDA.name()));
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar ordem de outro cliente")
    void deveRetornar404AoBuscarOrdemDeOutroCliente() throws Exception {
        Usuario dono = criarUsuario("dono@teste.com");
        Cliente clienteDono = criarCliente(dono, "70488722500");
        Veiculo veiculoDono = criarVeiculo(clienteDono, "BRA2E19");
        OrdemServico ordem = ordemServicoRepository.salvar(criarOrdem(veiculoDono, StatusOrdemServico.RECEBIDA));

        Usuario outro = criarUsuario("outro@teste.com");
        criarCliente(outro, "98765432100");

        mockMvc.perform(get("/ordens-servico/{id}/cliente", ordem.getId())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.subject(outro.getEmail()))
                                .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar lista vazia de tempo medio quando nao ha tempos persistidos")
    void deveRetornarTempoMedioDosServicos() throws Exception {
        Usuario usuario = criarUsuario("admin@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");
        Servico servico = servicoRepository.save(new Servico("Diagnóstico", "Diagnóstico completo", new BigDecimal("80.00")));

        ItemServico itemServico = new ItemServico(servico, 1, servico.getPrecoBase());
        itemServico.iniciarExecucao();
        itemServico.finalizarExecucao();

        OrdemServico ordem = criarOrdem(veiculo, StatusOrdemServico.FINALIZADA);
        ordem.setItensServico(List.of(itemServico));
        ordemServicoRepository.salvar(ordem);

        mockMvc.perform(get("/ordens-servico/servicos/tempo-medio")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Deve consultar status da ordem")
    void deveConsultarStatusDaOrdem() throws Exception {
        Usuario usuario = criarUsuario("admin@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");
        OrdemServico ordem = ordemServicoRepository.salvar(criarOrdem(veiculo, StatusOrdemServico.EM_DIAGNOSTICO));

        mockMvc.perform(get("/ordens-servico/{id}/consultar-status", ordem.getId())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(content().string("\"EM_DIAGNOSTICO\""));
    }

    @Test
    @DisplayName("Deve recusar orcamento da ordem")
    void deveRecusarOrcamentoDaOrdem() throws Exception {
        Usuario usuario = criarUsuario("admin@teste.com");
        Cliente cliente = criarCliente(usuario, "70488722500");
        Veiculo veiculo = criarVeiculo(cliente, "BRA2E19");
        OrdemServico ordem = criarOrdem(veiculo, StatusOrdemServico.AGUARDANDO_APROVACAO);
        ordem.setSagaId("saga-1");
        ordem.setSagaStatus(StatusSagaOrdemServico.ORCAMENTO_SOLICITADO);
        ordem = ordemServicoRepository.salvar(ordem);

        mockMvc.perform(post("/ordens-servico/{id}/recusar-orcamento", ordem.getId())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());

        OrdemServico atualizada = ordemServicoRepository.buscarPorId(ordem.getId()).orElseThrow();
        assertEquals(StatusOrdemServico.RECEBIDA, atualizada.getStatus());
        assertEquals(StatusSagaOrdemServico.CANCELADA, atualizada.getSagaStatus());
    }

    private Usuario criarUsuario(String email) {
        return usuarioRepository.salvar(new Usuario("Usuário Teste", email, "senha123"));
    }

    private Cliente criarCliente(Usuario usuario, String documento) {
        Cliente cliente = new Cliente("Cliente Teste", documento, "11999999999");
        cliente.setUsuario(usuario);
        return clienteRepository.salvar(cliente);
    }

    private Veiculo criarVeiculo(Cliente cliente, String placa) {
        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, placa, Cor.AZUL, Combustivel.FLEX, 20000, placa + "REN", cliente);
        return veiculoRepository.salvar(veiculo);
    }

    private OrdemServico criarOrdem(Veiculo veiculo, StatusOrdemServico status) {
        OrdemServico ordem = new OrdemServico();
        ordem.setVeiculo(veiculo);
        ordem.setStatus(status);
        ordem.setDataAbertura(LocalDateTime.now().minusHours(4));
        ordem.setDataUltimaAlteracao(LocalDateTime.now().minusHours(1));
        return ordem;
    }
}
