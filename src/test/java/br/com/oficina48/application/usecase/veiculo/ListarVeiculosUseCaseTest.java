package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarVeiculosUseCaseTest {

    @Test
    void deveListarVeiculos() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        ListarVeiculosUseCase useCase = new ListarVeiculosUseCase(repository);
        List<Veiculo> veiculos = List.of(new Veiculo());
        when(repository.listarTodos()).thenReturn(veiculos);

        assertEquals(veiculos, useCase.executar());
    }
}
