package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PecaRepositoryTest {

    @Autowired
    private PecaRepository pecaRepository;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Deve salvar uma peça com sucesso incluindo código do fabricante")
    void deveSalvarPeca() {
        Peca peca = new Peca("Amortecedor Dianteiro", "COFAP-123", new BigDecimal("450.00"), 10);

        Peca salva = pecaRepository.salvar(peca);

        assertNotNull(salva.getId());
        assertEquals("Amortecedor Dianteiro", salva.getNome());
        assertEquals("COFAP-123", salva.getCodigoFabricante());
        assertEquals(0, new BigDecimal("450.00").compareTo(salva.getPreco()));
    }

    @Test
    @DisplayName("Deve buscar uma peça por ID com sucesso")
    void deveBuscarPorId() {
        Peca peca = pecaRepository.salvar(new Peca("Pastilha de Freio", "FRASLE-X", new BigDecimal("120.00"), 5));

        Optional<Peca> encontrada = pecaRepository.buscarPorId(peca.getId());

        assertTrue(encontrada.isPresent());
        assertEquals("FRASLE-X", encontrada.get().getCodigoFabricante());
    }

    @Test
    @DisplayName("Deve atualizar dados da peça usando o método da entidade")
    void deveAtualizarDadosPeca() {
        Peca peca = pecaRepository.salvar(new Peca("Filtro", "OLD-99", new BigDecimal("30.00"), 5));

        peca.atualizarDados("Filtro de Ar", "NEW-100", new BigDecimal("45.00"), 10);
        Peca atualizada = pecaRepository.salvar(peca);

        assertEquals("Filtro de Ar", atualizada.getNome());
        assertEquals("NEW-100", atualizada.getCodigoFabricante());
        assertEquals(10, atualizada.getQuantidadeEstoque());
    }

    @Test
    @DisplayName("Deve baixar o estoque corretamente")
    void deveBaixarEstoque() {
        Peca peca = pecaRepository.salvar(new Peca("Vela", "NGK-1", new BigDecimal("20.00"), 10));

        peca.baixarEstoque(4);
        Peca salva = pecaRepository.salvar(peca);

        assertEquals(6, salva.getQuantidadeEstoque());
    }

    @Test
    @DisplayName("Deve lançar exceção ao baixar estoque além do disponível")
    void deveLancarExcecaoEstoqueInsuficiente() {
        Peca peca = pecaRepository.salvar(new Peca("Pneu", "PIR-200", new BigDecimal("400.00"), 2));

        assertThrows(br.com.oficina48.infrastructure.exception.BusinessException.class, () -> peca.baixarEstoque(3));
    }

    @Test
    @DisplayName("Deve realizar a exclusão lógica (soft delete) com sucesso")
    void deveDeletarPeca() {
        Peca peca = pecaRepository.salvar(new Peca("Bateria", "MOURA-60", new BigDecimal("500.00"), 2));
        Long id = peca.getId();

        pecaRepository.deletar(id);

        entityManager.flush();
        entityManager.clear();

        Optional<Peca> removida = pecaRepository.buscarPorId(id);
        assertTrue(removida.isEmpty());
    }

    @Test
    @DisplayName("Deve verificar se uma peça existe por nome")
    void deveVerificarSeExiste() {
        String nome = "Correia Dentada";
        Peca peca = new Peca(nome, "GATES-X", new BigDecimal("150.00"), 1);
        pecaRepository.salvar(peca);

        Boolean existe = pecaRepository.existe(peca);

        assertTrue(existe);
    }
}