package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarServicoPorIdUseCaseTest {

    @Mock
    private ServicoRepository repository;

    @InjectMocks
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    private Servico servico;

    @BeforeEach
    void setUp() {
        servico = new Servico("Troca de Óleo", "Troca de óleo do motor", new BigDecimal("89.90"));
    }

    @Test
    @DisplayName("Deve buscar serviço por ID com sucesso")
    void deveBuscarServicoPorIdComSucesso() {
        when(repository.findById(1L)).thenReturn(Optional.of(servico));

        Servico resultado = buscarServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals("Troca de Óleo", resultado.getNome());
        assertEquals("Troca de óleo do motor", resultado.getDescricao());
        assertEquals(0, new BigDecimal("89.90").compareTo(resultado.getPrecoBase()));

        verify(repository).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando serviço não existe")
    void deveLancarExcecaoServicoNaoExiste() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        EntityNotFoundException excecao = assertThrows(EntityNotFoundException.class, () -> {
            buscarServicoPorIdUseCase.executar(999L);
        });

        assertEquals("Serviço com id [999] não encontrado", excecao.getMessage());
        verify(repository).findById(999L);
    }


    @Test
    @DisplayName("Deve buscar serviço com preço zero")
    void deveBuscarServicoComPrecoZero() {
        servico.setPrecoBase(BigDecimal.ZERO);

        when(repository.findById(1L)).thenReturn(Optional.of(servico));

        Servico resultado = buscarServicoPorIdUseCase.executar(1L);

        assertNotNull(resultado);
        assertEquals(BigDecimal.ZERO, resultado.getPrecoBase());

        verify(repository).findById(1L);
    }
}
