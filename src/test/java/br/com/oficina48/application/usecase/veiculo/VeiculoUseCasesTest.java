package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import br.com.oficina48.infrastructure.exception.InvalidFieldException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VeiculoUseCasesTest {

    @Mock
    private VeiculoRepository repository;

    @Mock
    private BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;

    @Test
    @DisplayName("Deve criar veiculo com placa valida")
    void deveCriarVeiculoComPlacaValida() {
        Veiculo veiculo = TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        CriarVeiculoUseCase useCase = new CriarVeiculoUseCase(repository);

        when(repository.buscarPorPlaca("BRA2E19")).thenReturn(Optional.empty());
        when(repository.salvar(veiculo)).thenReturn(veiculo);

        Veiculo resultado = useCase.executar(veiculo);

        assertSame(veiculo, resultado);
        verify(repository).buscarPorPlaca("BRA2E19");
        verify(repository).salvar(veiculo);
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar veiculo com placa invalida")
    void deveLancarExcecaoAoCriarVeiculoComPlacaInvalida() {
        Veiculo veiculo = TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        veiculo.setPlaca("placa-invalida");
        CriarVeiculoUseCase useCase = new CriarVeiculoUseCase(repository);

        InvalidFieldException exception = assertThrows(InvalidFieldException.class, () -> useCase.executar(veiculo));

        assertEquals(
                "Erro no campo 'A placa deve estar no formato ABC-1234 ou ABC1D23': placa-invalida",
                exception.getMessage()
        );
        verify(repository, never()).buscarPorPlaca("placa-invalida");
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar veiculo com placa duplicada")
    void deveLancarExcecaoAoCriarVeiculoComPlacaDuplicada() {
        Veiculo veiculo = TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        CriarVeiculoUseCase useCase = new CriarVeiculoUseCase(repository);

        when(repository.buscarPorPlaca("BRA2E19")).thenReturn(Optional.of(veiculo));

        EntityAlreadyExistsException exception = assertThrows(
                EntityAlreadyExistsException.class,
                () -> useCase.executar(veiculo)
        );

        assertEquals("Já existe um veículo cadastrado com esta placa [BRA2E19].", exception.getMessage());
    }

    @Test
    @DisplayName("Deve buscar veiculo por id")
    void deveBuscarVeiculoPorId() {
        Veiculo veiculo = TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        BuscarVeiculoPorIdUseCase useCase = new BuscarVeiculoPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.of(veiculo));

        Veiculo resultado = useCase.executar(1L);

        assertSame(veiculo, resultado);
    }

    @Test
    @DisplayName("Deve lancar excecao ao buscar veiculo inexistente")
    void deveLancarExcecaoAoBuscarVeiculoInexistente() {
        BuscarVeiculoPorIdUseCase useCase = new BuscarVeiculoPorIdUseCase(repository);

        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> useCase.executar(1L)
        );

        assertEquals("Veículo com id [1] não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Deve buscar veiculos por cliente")
    void deveBuscarVeiculosPorCliente() {
        List<Veiculo> veiculos = List.of(
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L))),
                TestFixtures.veiculo(2L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)))
        );
        BuscarVeiculoPorClienteUseCase useCase = new BuscarVeiculoPorClienteUseCase(repository);

        when(repository.buscarPorClienteId(1L)).thenReturn(veiculos);

        List<Veiculo> resultado = useCase.executar(1L);

        assertSame(veiculos, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve atualizar veiculo com placa valida")
    void deveAtualizarVeiculoComPlacaValida() {
        Veiculo existente = TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        Veiculo entrada = TestFixtures.veiculo(99L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        entrada.setPlaca("ABC-1234");
        entrada.setCor(Cor.VERMELHO);
        AtualizarVeiculoUseCase useCase = new AtualizarVeiculoUseCase(repository, buscarVeiculoPorIdUseCase);

        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(existente);
        when(repository.salvar(existente)).thenReturn(existente);

        Veiculo resultado = useCase.executar(1L, entrada);

        assertSame(existente, resultado);
        assertEquals("ABC-1234", resultado.getPlaca());
        assertEquals(Cor.VERMELHO, resultado.getCor());
    }

    @Test
    @DisplayName("Deve lancar excecao ao atualizar veiculo com placa invalida")
    void deveLancarExcecaoAoAtualizarVeiculoComPlacaInvalida() {
        Veiculo entrada = TestFixtures.veiculo(99L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));
        entrada.setPlaca("123");
        AtualizarVeiculoUseCase useCase = new AtualizarVeiculoUseCase(repository, buscarVeiculoPorIdUseCase);

        InvalidFieldException exception = assertThrows(
                InvalidFieldException.class,
                () -> useCase.executar(1L, entrada)
        );

        assertEquals(
                "Erro no campo 'A placa deve estar no formato ABC-1234 ou ABC1D23': 123",
                exception.getMessage()
        );
        verify(buscarVeiculoPorIdUseCase, never()).executar(1L);
    }

    @Test
    @DisplayName("Deve listar veiculos")
    void deveListarVeiculos() {
        List<Veiculo> veiculos = List.of(
                TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L))),
                TestFixtures.veiculo(2L, TestFixtures.cliente(2L, TestFixtures.usuario(2L)))
        );
        ListarVeiculosUseCase useCase = new ListarVeiculosUseCase(repository);

        when(repository.listarTodos()).thenReturn(veiculos);

        List<Veiculo> resultado = useCase.executar();

        assertSame(veiculos, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve deletar veiculo existente")
    void deveDeletarVeiculoExistente() {
        DeletarVeiculoUseCase useCase = new DeletarVeiculoUseCase(repository, buscarVeiculoPorIdUseCase);
        Veiculo veiculo = TestFixtures.veiculo(1L, TestFixtures.cliente(1L, TestFixtures.usuario(1L)));

        when(buscarVeiculoPorIdUseCase.executar(1L)).thenReturn(veiculo);

        useCase.executar(1L);

        verify(buscarVeiculoPorIdUseCase).executar(1L);
        verify(repository).deletar(1L);
    }
}
