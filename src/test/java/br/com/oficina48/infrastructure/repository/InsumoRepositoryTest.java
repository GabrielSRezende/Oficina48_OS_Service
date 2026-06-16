package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.entity.InsumoEntity;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import br.com.oficina48.infrastructure.repository.jpa.InsumoJpaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class InsumoRepositoryTest {

    @Autowired
    private InsumoRepository insumoRepository;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private InsumoJpaRepository jpaRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Deve salvar um insumo com sucesso")
    void deveSalvarInsumo() {
        Insumo insumo = new Insumo();
        insumo.setNome("Óleo 5W30");

        Insumo salvo = insumoRepository.salvar(insumo);

        assertNotNull(salvo.getId());
        assertEquals("Óleo 5W30", salvo.getNome());
    }

    @Test
    @DisplayName("Deve buscar um insumo por nome com sucesso")
    void deveBuscarPorNome() {
        Insumo insumo = new Insumo();
        insumo.setNome("Filtro de Ar");
        insumoRepository.salvar(insumo);

        Optional<Insumo> encontrado = insumoRepository.buscarPorNome("Filtro de Ar");

        assertTrue(encontrado.isPresent());
        assertEquals("Filtro de Ar", encontrado.get().getNome());
    }

    @Test
    @DisplayName("Deve retornar true se o insumo existe por nome")
    void deveVerificarSeExiste() {
        Insumo insumo = new Insumo();
        insumo.setNome("Pastilha de Freio");
        insumoRepository.salvar(insumo);

        Boolean existe = insumoRepository.existe(insumo);

        assertTrue(existe);
    }

    @Test
    @DisplayName("Deve listar todos os insumos não deletados")
    void deveListarTodos() {
        criarInsumoPersistido("Insumo A", null);
        criarInsumoPersistido("Insumo B", LocalDateTime.now()); // Deletado

        List<Insumo> lista = insumoRepository.listarTodos();

        assertEquals(1, lista.size());
        assertEquals("Insumo A", lista.get(0).getNome());
    }

    @Test
    @DisplayName("Deve realizar exclusão lógica atualizando o campo deletedAt")
    void deveDeletarLogicamente() {
        Insumo insumo = new Insumo();
        insumo.setNome("Insumo para Deletar");
        Insumo salvo = insumoRepository.salvar(insumo);

        insumoRepository.deletar(salvo.getId());
        entityManager.flush();
        entityManager.clear();

        Optional<Insumo> busca = insumoRepository.buscarPorId(salvo.getId());
        assertTrue(busca.isEmpty(), "Insumo não deve ser encontrado via repositório");

        InsumoEntity entityNoBanco = jpaRepository.findById(salvo.getId()).orElseThrow();
        assertNotNull(entityNoBanco.getDeletedAt());
    }

    private void criarInsumoPersistido(String nome, LocalDateTime deletedAt) {
        InsumoEntity entity = new InsumoEntity();
        entity.setNome(nome);
        entity.setDeletedAt(deletedAt);
        entityManager.persist(entity);
        entityManager.flush();
    }
}