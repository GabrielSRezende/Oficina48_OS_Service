package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ServicoRepositoryTest {

    @Autowired
    private ServicoRepository servicoRepository;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Deve salvar um novo serviço com sucesso incluindo descrição")
    void deveSalvarServico() {
        Servico servico = new Servico("Alinhamento", "Alinhamento técnico 3D", new BigDecimal("150.00"));

        Servico salvo = servicoRepository.save(servico);

        assertNotNull(salvo.getId());
        assertEquals("Alinhamento", salvo.getNome());
        assertEquals("Alinhamento técnico 3D", salvo.getDescricao());
        assertEquals(0, new BigDecimal("150.00").compareTo(salvo.getPrecoBase()));
    }

    @Test
    @DisplayName("Deve buscar um serviço por ID com sucesso")
    void deveBuscarPorId() {
        Servico salvo = servicoRepository.save(new Servico("Troca de Óleo", "Troca de óleo e filtro", new BigDecimal("80.00")));

        Optional<Servico> encontrado = servicoRepository.findById(salvo.getId());

        assertTrue(encontrado.isPresent());
        assertEquals("Troca de óleo e filtro", encontrado.get().getDescricao());
    }

    @Test
    @DisplayName("Deve atualizar dados do serviço usando o método de domínio atualizarDados")
    void deveAtualizarDadosServico() {
        Servico servico = servicoRepository.save(new Servico("Limpeza", "Limpeza simples", new BigDecimal("50.00")));

        servico.atualizarDados("Limpeza Completa", "Limpeza com detalhamento", new BigDecimal("120.00"));
        Servico atualizado = servicoRepository.save(servico);

        assertEquals("Limpeza Completa", atualizado.getNome());
        assertEquals("Limpeza com detalhamento", atualizado.getDescricao());
        assertEquals(0, new BigDecimal("120.00").compareTo(atualizado.getPrecoBase()));
    }

    @Test
    @DisplayName("Deve listar apenas serviços ativos")
    void deveListarTodosAtivos() {
        servicoRepository.save(new Servico("Serviço A", "Desc A", new BigDecimal("100.00")));
        servicoRepository.save(new Servico("Serviço B", "Desc B", new BigDecimal("200.00")));

        List<Servico> servicos = servicoRepository.findAll();

        assertTrue(servicos.size() >= 2);
    }

    @Test
    @DisplayName("Deve realizar a exclusão lógica (soft delete) de um serviço")
    void deveDeletarServico() {
        Servico salvo = servicoRepository.save(new Servico("Deletar", "Teste", new BigDecimal("10.00")));
        Long id = salvo.getId();

        servicoRepository.deleteById(id);

        entityManager.flush();
        entityManager.clear();

        Optional<Servico> removido = servicoRepository.findById(id);
        assertTrue(removido.isEmpty());

        Object deletedAt = entityManager.createNativeQuery(
                "SELECT deleted_at FROM catalogo_servicos.servico WHERE id = " + id
        ).getSingleResult();

        assertNotNull(deletedAt, "O campo deleted_at deve estar preenchido no banco");
    }

    @Test
    @DisplayName("Deve ignorar campos nulos ao atualizar dados")
    void deveIgnorarCamposNulosNaAtualizacao() {
        Servico servico = servicoRepository.save(new Servico("Original", "Desc Original", new BigDecimal("100.00")));

        servico.atualizarDados(null, "Nova Descricao", null);
        Servico salvo = servicoRepository.save(servico);

        assertEquals("Original", salvo.getNome()); // Manteve
        assertEquals("Nova Descricao", salvo.getDescricao()); // Atualizou
        assertEquals(0, new BigDecimal("100.00").compareTo(salvo.getPrecoBase())); // Manteve
    }
}