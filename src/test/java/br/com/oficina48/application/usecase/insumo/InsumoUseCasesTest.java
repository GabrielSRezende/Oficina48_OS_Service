package br.com.oficina48.application.usecase.insumo;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InsumoUseCasesTest {

    @Mock
    private InsumoRepository repository;

    @Mock
    private BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    @Test
    @DisplayName("Deve criar insumo quando nome nao existe")
    void deveCriarInsumoQuandoNomeNaoExiste() {
        Insumo insumo = TestFixtures.insumo(1L);
        CriarInsumoUseCase useCase = new CriarInsumoUseCase(repository);

        when(repository.buscarPorNome(insumo.getNome())).thenReturn(Optional.empty());
        when(repository.salvar(insumo)).thenReturn(insumo);

        Insumo resultado = useCase.executar(insumo);

        assertSame(insumo, resultado);
        verify(repository).buscarPorNome(insumo.getNome());
        verify(repository).salvar(insumo);
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar insumo com nome duplicado")
    void deveLancarExcecaoAoCriarInsumoDuplicado() {
        Insumo insumo = TestFixtures.insumo(1L);
        CriarInsumoUseCase useCase = new CriarInsumoUseCase(repository);

        when(repository.buscarPorNome(insumo.getNome())).thenReturn(Optional.of(insumo));

        EntityAlreadyExistsException exception = assertThrows(
                EntityAlreadyExistsException.class,
                () -> useCase.executar(insumo)
        );

        assertEquals("Já existe um insumo cadastrado com o nome [Insumo 1].", exception.getMessage());
        verify(repository).buscarPorNome(insumo.getNome());
    }

    @Test
    @DisplayName("Deve buscar insumo por id")
    void deveBuscarInsumoPorId() {
        Insumo insumo = TestFixtures.insumo(1L);
        BuscarInsumoPorIdUseCase useCase = new BuscarInsumoPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(insumo));

        Insumo resultado = useCase.executar(1L);

        assertSame(insumo, resultado);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar insumo inexistente")
    void deveLancarExcecaoAoBuscarInsumoInexistente() {
        BuscarInsumoPorIdUseCase useCase = new BuscarInsumoPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L)
        );

        assertEquals("Insumo com id [1] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve atualizar dados do insumo")
    void deveAtualizarDadosDoInsumo() {
        Insumo existente = TestFixtures.insumo(1L);
        Insumo entrada = new Insumo("Novo Nome", "KG", new BigDecimal("31.50"), new BigDecimal("8.00"));
        AtualizarInsumoUseCase useCase = new AtualizarInsumoUseCase(repository, buscarInsumoPorIdUseCase);

        when(buscarInsumoPorIdUseCase.executar(1L)).thenReturn(existente);
        when(repository.salvar(existente)).thenReturn(existente);

        Insumo resultado = useCase.executar(1L, entrada);

        assertSame(existente, resultado);
        assertEquals("Novo Nome", resultado.getNome());
        assertEquals("KG", resultado.getUnidade());
        assertEquals(0, new BigDecimal("31.50").compareTo(resultado.getPrecoUnitario()));
        verify(repository).salvar(existente);
    }

    @Test
    @DisplayName("Deve listar insumos")
    void deveListarInsumos() {
        List<Insumo> insumos = List.of(TestFixtures.insumo(1L), TestFixtures.insumo(2L));
        ListarInsumosUseCase useCase = new ListarInsumosUseCase(repository);

        when(repository.listarTodos()).thenReturn(insumos);

        List<Insumo> resultado = useCase.executar();

        assertSame(insumos, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve deletar insumo existente")
    void deveDeletarInsumoExistente() {
        DeletarInsumoUseCase useCase = new DeletarInsumoUseCase(repository, buscarInsumoPorIdUseCase);
        Insumo insumo = TestFixtures.insumo(1L);

        when(buscarInsumoPorIdUseCase.executar(1L)).thenReturn(insumo);

        useCase.executar(1L);

        verify(buscarInsumoPorIdUseCase).executar(1L);
        verify(repository).deletar(1L);
    }
}
