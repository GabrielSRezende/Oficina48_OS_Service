package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.InvalidFieldException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AtualizarVeiculoUseCaseTest {

    @Test
    void deveAtualizarVeiculo() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        BuscarVeiculoPorIdUseCase buscar = mock(BuscarVeiculoPorIdUseCase.class);
        AtualizarVeiculoUseCase useCase = new AtualizarVeiculoUseCase(repository, buscar);

        Veiculo atual = new Veiculo();
        when(buscar.executar(1L)).thenReturn(atual);
        when(repository.salvar(atual)).thenReturn(atual);

        Veiculo entrada = new Veiculo("Ford", "Ka", 2020, "ABC1234", Cor.PRETO, Combustivel.FLEX, 100, "1", 1L);
        Veiculo resultado = useCase.executar(1L, entrada);

        assertEquals("ABC1234", resultado.getPlaca());
        assertEquals("Ford", resultado.getMarca());
    }

    @Test
    void deveLancarQuandoPlacaInvalida() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        BuscarVeiculoPorIdUseCase buscar = mock(BuscarVeiculoPorIdUseCase.class);
        AtualizarVeiculoUseCase useCase = new AtualizarVeiculoUseCase(repository, buscar);
        Veiculo entrada = new Veiculo("Ford", "Ka", 2020, "INV", Cor.PRETO, Combustivel.FLEX, 100, "1", 1L);

        assertThrows(InvalidFieldException.class, () -> useCase.executar(1L, entrada));
    }
}
