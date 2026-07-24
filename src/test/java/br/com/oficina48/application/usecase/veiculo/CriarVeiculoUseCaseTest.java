package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.InvalidFieldException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CriarVeiculoUseCaseTest {

    @Test
    void deveCriarVeiculo() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        CriarVeiculoUseCase useCase = new CriarVeiculoUseCase(repository);
        Veiculo veiculo = novoVeiculo("ABC1234");
        when(repository.buscarPorPlaca("ABC1234")).thenReturn(Optional.empty());
        when(repository.salvar(veiculo)).thenReturn(veiculo);

        assertSame(veiculo, useCase.executar(veiculo));
    }

    @Test
    void deveLancarQuandoPlacaInvalida() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        CriarVeiculoUseCase useCase = new CriarVeiculoUseCase(repository);
        Veiculo veiculoInvalido = novoVeiculo("INV");

        assertThrows(InvalidFieldException.class, () -> useCase.executar(veiculoInvalido));
    }

    @Test
    void deveLancarQuandoPlacaJaExiste() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        CriarVeiculoUseCase useCase = new CriarVeiculoUseCase(repository);
        Veiculo veiculo = novoVeiculo("ABC1234");
        when(repository.buscarPorPlaca("ABC1234")).thenReturn(Optional.of(new Veiculo()));

        assertThrows(EntityAlreadyExistsException.class, () -> useCase.executar(veiculo));
    }

    private Veiculo novoVeiculo(String placa) {
        return new Veiculo("Ford", "Ka", 2020, placa, Cor.PRETO, Combustivel.FLEX, 100, "1", 1L);
    }
}
