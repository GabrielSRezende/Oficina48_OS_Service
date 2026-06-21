package br.com.oficina48.integration;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.PerfilRepository;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.domain.repository.VeiculoRepository;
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
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VeiculoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    private Perfil perfilAdmin;

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores
        veiculoRepository.listarTodos().forEach(v -> veiculoRepository.deletar(v.getId()));
        clienteRepository.listarTodos().forEach(c -> clienteRepository.deletar(c.getId()));
        usuarioRepository.listarTodos().forEach(u -> usuarioRepository.deletar(u.getId()));
        perfilRepository.listarTodos().forEach(p -> perfilRepository.deletar(p.getId()));

        // Criar perfil para os testes
        perfilAdmin = new Perfil("ADMIN");
        perfilAdmin = perfilRepository.salvar(perfilAdmin);
    }

    @Test
    @DisplayName("Deve criar um novo veículo com sucesso")
    void deveCriarVeiculo() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "12345678909", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        String veiculoRequest = """
            {
                "marca": "Ford",
                "modelo": "Fiesta",
                "ano": 2015,
                "placa": "BRA2E19",
                "cor": "AZUL",
                "combustivel": "GASOLINA",
                "quilometragem": 20000,
                "renavam": "12345678901",
                "clienteId": %d
            }
            """.formatted(cliente.getId());

        mockMvc.perform(post("/veiculos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(veiculoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.marca").value("Ford"))
                .andExpect(jsonPath("$.modelo").value("Fiesta"))
                .andExpect(jsonPath("$.placa").value("BRA2E19"))
                .andExpect(jsonPath("$.clienteId").value(cliente.getId()));

        final var veiculos = veiculoRepository.listarTodos();
        assertEquals(1, veiculos.size(), "Deveria haver exatamente um veículo no repositório");
    }

    @Test
    @DisplayName("Deve listar todos os veículos")
    void deveListarVeiculos() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "12345678909", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        Veiculo veiculo1 = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.GASOLINA, 20000, "12345678901", cliente);
        veiculo1 = veiculoRepository.salvar(veiculo1);

        Veiculo veiculo2 = new Veiculo("Chevrolet", "Onix", 2020, "XYZ3F22", Cor.VERMELHO, Combustivel.GASOLINA, 15000, "98765432109", cliente);
        veiculo2 = veiculoRepository.salvar(veiculo2);

        mockMvc.perform(get("/veiculos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Deve buscar veículo por ID")
    void deveBuscarVeiculoPorId() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "12345678909", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.GASOLINA, 20000, "12345678901", cliente);
        veiculo = veiculoRepository.salvar(veiculo);

        mockMvc.perform(get("/veiculos/{id}", veiculo.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(veiculo.getId()))
                .andExpect(jsonPath("$.marca").value("Ford"))
                .andExpect(jsonPath("$.modelo").value("Fiesta"))
                .andExpect(jsonPath("$.placa").value("BRA2E19"));
    }

    @Test
    @DisplayName("Deve buscar veículos por cliente")
    void deveBuscarVeiculosPorCliente() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "12345678909", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        Veiculo veiculo1 = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.GASOLINA, 20000, "12345678901", cliente);
        veiculoRepository.salvar(veiculo1);

        Veiculo veiculo2 = new Veiculo("Chevrolet", "Onix", 2020, "XYZ3F22", Cor.VERMELHO, Combustivel.GASOLINA, 15000, "98765432109", cliente);
        veiculoRepository.salvar(veiculo2);

        mockMvc.perform(get("/veiculos/cliente/{clienteId}", cliente.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clienteId").value(cliente.getId()));
    }

    @Test
    @DisplayName("Deve atualizar um veículo existente")
    void deveAtualizarVeiculo() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "12345678909", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.GASOLINA, 20000, "12345678901", cliente);
        veiculo = veiculoRepository.salvar(veiculo);

        String veiculoUpdateRequest = """
            {
                "marca": "Ford",
                "modelo": "Fiesta",
                "ano": 2016,
                "placa": "BRA2E20",
                "cor": "VERMELHO",
                "combustivel": "GASOLINA",
                "quilometragem": 25000,
                "renavam": "12345678901",
                "clienteId": %d
            }
            """.formatted(cliente.getId());

        mockMvc.perform(put("/veiculos/{id}", veiculo.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(veiculoUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(veiculo.getId()))
                .andExpect(jsonPath("$.ano").value(2016))
                .andExpect(jsonPath("$.placa").value("BRA2E20"))
                .andExpect(jsonPath("$.cor").value("VERMELHO"))
                .andExpect(jsonPath("$.quilometragem").value(25000));
    }

    @Test
    @DisplayName("Deve deletar um veículo existente")
    void deveDeletarVeiculo() throws Exception {
        Usuario usuario = new Usuario("Usuário Teste", "teste@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João da Silva", "98765432100", "11999999999");
        cliente.setUsuario(usuario);
        cliente = clienteRepository.salvar(cliente);

        Veiculo veiculo = new Veiculo("Ford", "Fiesta", 2015, "BRA2E19", Cor.AZUL, Combustivel.GASOLINA, 20000, "12345678901", cliente);
        veiculo = veiculoRepository.salvar(veiculo);

        mockMvc.perform(delete("/veiculos/{id}", veiculo.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        final var veiculos = veiculoRepository.listarTodos();
        assertEquals(0, veiculos.size(), "Não deveria haver veículos no repositório após deleção");
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar veículo por ID inexistente")
    void deveRetornar404BuscarVeiculoInexistente() throws Exception {
        mockMvc.perform(get("/veiculos/999")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar erro ao criar veículo com dados inválidos")
    void deveRetornarErroCriarVeiculoDadosInvalidos() throws Exception {
        String veiculoRequest = """
            {
                "marca": "",
                "modelo": "",
                "ano": 0,
                "placa": "",
                "cor": "AZUL",
                "combustivel": "FLEX",
                "quilometragem": -1,
                "renavam": "",
                "clienteId": null
            }
            """;

        mockMvc.perform(post("/veiculos")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(veiculoRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());
    }
}
