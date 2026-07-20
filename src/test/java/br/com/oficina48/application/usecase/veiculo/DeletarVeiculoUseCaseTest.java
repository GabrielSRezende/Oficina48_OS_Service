package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeletarVeiculoUseCaseTest {

    @Test
    void deveBuscarEDeletar() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        BuscarVeiculoPorIdUseCase buscar = mock(BuscarVeiculoPorIdUseCase.class);
        DeletarVeiculoUseCase useCase = new DeletarVeiculoUseCase(repository, buscar);
        when(buscar.executar(1L)).thenReturn(new Veiculo());

        useCase.executar(1L);

        verify(buscar).executar(1L);
        verify(repository).deletar(1L);
    }
}
