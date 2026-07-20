package br.com.oficina48.bdd;

import br.com.oficina48.application.dto.OrdemServicoRequest;
import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.domain.repository.VeiculoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class CriarOrdemServicoSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Veiculo veiculo;
    private MvcResult response;

    @Dado("que existe um veiculo valido cadastrado")
    public void queExisteUmVeiculoValidoCadastrado() {
        jdbcTemplate.update("DELETE FROM ordem_servico.ordem_servico");
        veiculoRepository.listarTodos().forEach(v -> veiculoRepository.deletar(v.getId()));
        clienteRepository.listarTodos().forEach(c -> clienteRepository.deletar(c.getId()));
        usuarioRepository.listarTodos().forEach(u -> usuarioRepository.deletar(u.getId()));

        Usuario usuario = new Usuario("Usuário BDD", "bdd@oficina48.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("Cliente BDD", "70488722500", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        veiculo = new Veiculo(
                "Ford",
                "Fiesta",
                2015,
                "BRA2E19",
                Cor.AZUL,
                Combustivel.GASOLINA,
                20000,
                "12345678901",
                cliente
        );
        veiculo = veiculoRepository.salvar(veiculo);
    }

    @Quando("eu envio uma requisicao para criar uma ordem de servico")
    public void euEnvioUmaRequisicaoParaCriarUmaOrdemDeServico() throws Exception {
        OrdemServicoRequest request = new OrdemServicoRequest(veiculo.getId(), "Cliente relatou barulho no motor");

        response = mockMvc.perform(post("/ordens-servico")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
    }

    @Entao("a ordem de servico e criada com sucesso")
    public void aOrdemDeServicoECriadaComSucesso() throws Exception {
        assertNotNull(response);
        assertEquals(201, response.getResponse().getStatus());
        assertNotNull(response.getResponse().getHeader("Location"));

        String body = response.getResponse().getContentAsString();
        JsonNode criada = objectMapper.readTree(body);

        assertNotNull(criada.get("id"));
        assertEquals(StatusOrdemServico.RECEBIDA.name(), criada.get("status").asText());
        assertEquals("Cliente relatou barulho no motor", criada.get("observacoes").asText());
        assertEquals(veiculo.getId(), criada.get("veiculoId").asLong());

        List<Map<String, Object>> ordens = jdbcTemplate.queryForList(
                "SELECT id, veiculo_id, status, observacoes FROM ordem_servico.ordem_servico"
        );
        assertEquals(1, ordens.size());
        assertEquals(StatusOrdemServico.RECEBIDA.name(), ordens.get(0).get("status"));
        assertEquals(((Number) veiculo.getId()).longValue(), ((Number) ordens.get(0).get("veiculo_id")).longValue());
        assertEquals("Cliente relatou barulho no motor", ordens.get(0).get("observacoes"));
    }
}
