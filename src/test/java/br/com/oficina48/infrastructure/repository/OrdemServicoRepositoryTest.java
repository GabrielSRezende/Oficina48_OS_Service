package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.VeiculoMapper;
import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.entity.ClienteEntity;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import br.com.oficina48.infrastructure.entity.UsuarioEntity;
import br.com.oficina48.infrastructure.entity.VeiculoEntity;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrdemServicoRepositoryTest {

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private EntityManager entityManager;

    private VeiculoEntity veiculoPersistido;

    private ClienteEntity clientePersistido;

    @Autowired
    private VeiculoMapper veiculoMapper;

    @BeforeEach
    void setUp() {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome("Dono da Oficina");
        usuario.setEmail("dono@oficina.com");
        entityManager.persist(usuario);

        clientePersistido = new ClienteEntity();
        clientePersistido.setNome("Carlos Alberto");
        clientePersistido.setDocumento("16688237806");
        clientePersistido.setUsuario(usuario);
        entityManager.persist(clientePersistido);
        entityManager.flush();

        veiculoPersistido = new VeiculoEntity();
        veiculoPersistido.setMarca("Volkswagen");
        veiculoPersistido.setModelo("Gol");
        veiculoPersistido.setAno(2022);
        veiculoPersistido.setPlaca("ABC1234");
        veiculoPersistido.setCor(Cor.BRANCO);
        veiculoPersistido.setCombustivel(Combustivel.FLEX);
        veiculoPersistido.setQuilometragem(15000);
        veiculoPersistido.setCliente(clientePersistido); // Vínculo com Cliente
        entityManager.persist(veiculoPersistido);

        entityManager.flush();
    }

    @Test
    @DisplayName("Deve salvar OS com itens de serviço e validar cálculo usando precoBase")
    void deveSalvarOSComServicos() {
        Servico servico = new Servico("Troca de Óleo", "Troca completa com filtro", new BigDecimal("120.00"));
        servico = servicoRepository.save(servico); // Agora o serviço existe de fato no banco

        OrdemServico os = new OrdemServico();
        os.setStatus(StatusOrdemServico.RECEBIDA);
        os.setDataAbertura(LocalDateTime.now());

        os.setVeiculo(veiculoMapper.toModel(veiculoPersistido));

        os.adicionarServico(servico, 1);

        OrdemServico salva = ordemServicoRepository.salvar(os);

        assertNotNull(salva.getId());

        entityManager.flush();
        entityManager.clear();

        OrdemServicoEntity entityNoBanco = entityManager.find(OrdemServicoEntity.class, salva.getId());
        assertNotNull(entityNoBanco);
        assertEquals(0, new BigDecimal("120.00").compareTo(entityNoBanco.getValorOrcamento()));
    }

    @Test
    @DisplayName("Deve testar a atualização de dados da OS (editarCompleta)")
    void deveEditarOSCompleta() {
        OrdemServicoEntity osEntity = criarOSEntityBase();

        OrdemServico os = ordemServicoRepository.buscarPorId(osEntity.getId()).get();

        Veiculo novoVeiculo = new Veiculo();
        novoVeiculo.setId(veiculoPersistido.getId());

        os.editarCompleta(novoVeiculo, "Nova Observação", new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        ordemServicoRepository.salvar(os);

        OrdemServicoEntity atualizada = entityManager.find(OrdemServicoEntity.class, osEntity.getId());
        assertEquals("Nova Observação", atualizada.getObservacoes());
    }

    private OrdemServicoEntity criarOSEntityBase() {
        OrdemServicoEntity os = new OrdemServicoEntity();
        os.setVeiculo(veiculoPersistido);
        os.setStatus(StatusOrdemServico.RECEBIDA);
        os.setDataAbertura(LocalDateTime.now());
        os.setObservacoes("Original");
        entityManager.persist(os);
        entityManager.flush();
        return os;
    }
}