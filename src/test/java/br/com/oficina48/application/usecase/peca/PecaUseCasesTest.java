package br.com.oficina48.application.usecase.peca;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PecaUseCasesTest {

    @Mock
    private PecaRepository repository;

    @Mock
    private BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    @Test
    @DisplayName("Deve criar peca")
    void deveCriarPeca() {
        Peca peca = TestFixtures.peca(1L);
        CriarPecaUseCase useCase = new CriarPecaUseCase(repository);

        when(repository.buscarPorCodigoFabricante(peca.getCodigoFabricante())).thenReturn(Optional.empty());
        when(repository.salvar(peca)).thenReturn(peca);

        Peca resultado = useCase.executar(peca);

        assertSame(peca, resultado);
        verify(repository).buscarPorCodigoFabricante(peca.getCodigoFabricante());
        verify(repository).salvar(peca);
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar peca com codigo duplicado")
    void deveLancarExcecaoAoCriarPecaComCodigoDuplicado() {
        Peca peca = TestFixtures.peca(1L);
        CriarPecaUseCase useCase = new CriarPecaUseCase(repository);

        when(repository.buscarPorCodigoFabricante(peca.getCodigoFabricante())).thenReturn(Optional.of(peca));

        EntityAlreadyExistsException exception = assertThrows(
                EntityAlreadyExistsException.class,
                () -> useCase.executar(peca)
        );

        assertEquals("Já existe peça com código do fabricante [COD-1].", exception.getMessage());
    }

    @Test
    @DisplayName("Deve buscar peca por id")
    void deveBuscarPecaPorId() {
        Peca peca = TestFixtures.peca(1L);
        BuscarPecaPorIdUseCase useCase = new BuscarPecaPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(peca));

        Peca resultado = useCase.executar(1L);

        assertSame(peca, resultado);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar peca inexistente")
    void deveLancarExcecaoAoBuscarPecaInexistente() {
        BuscarPecaPorIdUseCase useCase = new BuscarPecaPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L)
        );

        assertEquals("Peça com id [1] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve atualizar dados da peca")
    void deveAtualizarDadosDaPeca() {
        Peca existente = TestFixtures.peca(1L);
        Peca entrada = new Peca("Nova Peca", "COD-NOVO", new BigDecimal("90.00"), 3);
        AtualizarPecaUseCase useCase = new AtualizarPecaUseCase(repository, buscarPecaPorIdUseCase);

        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(existente);
        when(repository.salvar(existente)).thenReturn(existente);

        Peca resultado = useCase.executar(1L, entrada);

        assertSame(existente, resultado);
        assertEquals("Nova Peca", resultado.getNome());
        assertEquals("COD-NOVO", resultado.getCodigoFabricante());
        assertEquals(0, new BigDecimal("90.00").compareTo(resultado.getPreco()));
        assertEquals(3, resultado.getQuantidadeEstoque());
    }

    @Test
    @DisplayName("Deve listar pecas")
    void deveListarPecas() {
        List<Peca> pecas = List.of(TestFixtures.peca(1L), TestFixtures.peca(2L));
        ListarPecasUseCase useCase = new ListarPecasUseCase(repository);

        when(repository.listarTodos()).thenReturn(pecas);

        List<Peca> resultado = useCase.executar();

        assertSame(pecas, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve deletar peca existente")
    void deveDeletarPecaExistente() {
        DeletarPecaUseCase useCase = new DeletarPecaUseCase(repository, buscarPecaPorIdUseCase);
        Peca peca = TestFixtures.peca(1L);

        when(buscarPecaPorIdUseCase.executar(1L)).thenReturn(peca);

        useCase.executar(1L);

        verify(buscarPecaPorIdUseCase).executar(1L);
        verify(repository).deletar(1L);
    }
}
