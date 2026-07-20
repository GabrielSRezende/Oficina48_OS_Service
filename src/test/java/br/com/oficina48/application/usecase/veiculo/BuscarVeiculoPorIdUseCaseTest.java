package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BuscarVeiculoPorIdUseCaseTest {

    @Test
    void deveBuscarVeiculo() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        BuscarVeiculoPorIdUseCase useCase = new BuscarVeiculoPorIdUseCase(repository);
        Veiculo veiculo = new Veiculo();
        when(repository.buscarPorId(1L)).thenReturn(Optional.of(veiculo));

        assertSame(veiculo, useCase.executar(1L));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        BuscarVeiculoPorIdUseCase useCase = new BuscarVeiculoPorIdUseCase(repository);
        when(repository.buscarPorId(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> useCase.executar(1L));
    }
}
