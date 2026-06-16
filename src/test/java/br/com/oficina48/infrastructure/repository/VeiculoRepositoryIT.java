package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VeiculoRepositoryIT {

    @Autowired
    private VeiculoRepository veiculoRepository;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    private Cliente clienteDono;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario("Dono Teste", "dono@teste.com", "123456");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("João Silva", "70488722500", "11988887777");
        cliente.setUsuario(usuario);
        clienteDono = clienteRepository.salvar(cliente);
    }

    @Test
    @DisplayName("Deve salvar um veículo com sucesso")
    void deveSalvarVeiculo() {
        Veiculo veiculo = new Veiculo("Toyota", "Corolla", 2022, "BRA2E19", Cor.PRATA, Combustivel.FLEX, 15000, "123456789", clienteDono);
        Veiculo salvo = veiculoRepository.salvar(veiculo);
        assertNotNull(salvo.getId());
        assertEquals("BRA2E19", salvo.getPlaca());
    }

    @Test
    @DisplayName("Deve buscar veículo por placa")
    void deveBuscarPorPlaca() {
        veiculoRepository.salvar(new Veiculo("Honda", "Civic", 2021, "HON1234", Cor.PRETO, Combustivel.FLEX, 10000, "987", clienteDono));
        Optional<Veiculo> encontrado = veiculoRepository.buscarPorPlaca("HON1234");
        assertTrue(encontrado.isPresent());
    }

    @Test
    @DisplayName("Deve atualizar os dados de um veículo")
    void deveAtualizarVeiculo() {
        Veiculo veiculo = veiculoRepository.salvar(new Veiculo("Fiat", "Argo", 2021, "ARG1234", Cor.CINZA, Combustivel.FLEX, 20000, "555", clienteDono));

        veiculo.setModelo("Argo Trekking");
        veiculoRepository.salvar(veiculo);

        entityManager.flush();
        entityManager.clear();

        Optional<Veiculo> atualizado = veiculoRepository.buscarPorId(veiculo.getId());
        assertTrue(atualizado.isPresent());
        assertEquals("Argo Trekking", atualizado.get().getModelo());
    }

    @Test
    @DisplayName("Deve realizar exclusão lógica (soft delete)")
    void deveDeletarVeiculo() {
        Veiculo salvo = veiculoRepository.salvar(new Veiculo("Fiat", "Uno", 2010, "UNO9999", Cor.BRANCO, Combustivel.GASOLINA, 50000, "555", clienteDono));
        Long id = salvo.getId();

        veiculoRepository.deletar(id);

        entityManager.flush();
        entityManager.clear();

        Optional<Veiculo> removido = veiculoRepository.buscarPorId(id);
        assertTrue(removido.isEmpty());
    }
}