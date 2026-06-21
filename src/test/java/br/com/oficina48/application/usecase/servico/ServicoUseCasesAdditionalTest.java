package br.com.oficina48.application.usecase.servico;

import br.com.oficina48.TestFixtures;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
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
class ServicoUseCasesAdditionalTest {

    @Mock
    private ServicoRepository repository;

    @Mock
    private BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    @Test
    @DisplayName("Deve criar servico")
    void deveCriarServico() {
        Servico servico = TestFixtures.servico(1L);
        CriarServicoUseCase useCase = new CriarServicoUseCase(repository);

        when(repository.buscarPorNome(servico.getNome())).thenReturn(Optional.empty());
        when(repository.save(servico)).thenReturn(servico);

        Servico resultado = useCase.executar(servico);

        assertSame(servico, resultado);
        verify(repository).buscarPorNome(servico.getNome());
        verify(repository).save(servico);
    }

    @Test
    @DisplayName("Deve lancar excecao ao criar servico com nome duplicado")
    void deveLancarExcecaoAoCriarServicoComNomeDuplicado() {
        Servico servico = TestFixtures.servico(1L);
        CriarServicoUseCase useCase = new CriarServicoUseCase(repository);

        when(repository.buscarPorNome(servico.getNome())).thenReturn(Optional.of(servico));

        EntityAlreadyExistsException exception = assertThrows(
                EntityAlreadyExistsException.class,
                () -> useCase.executar(servico)
        );

        assertEquals("Já existe serviço com nome [Servico 1].", exception.getMessage());
    }

    @Test
    @DisplayName("Deve atualizar servico")
    void deveAtualizarServico() {
        Servico existente = TestFixtures.servico(1L);
        Servico entrada = new Servico("Servico Atualizado", "Descricao Atualizada", new BigDecimal("150.00"));
        AtualizarServicoUseCase useCase = new AtualizarServicoUseCase(repository, buscarServicoPorIdUseCase);

        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(existente);
        when(repository.save(existente)).thenReturn(existente);

        Servico resultado = useCase.executar(1L, entrada);

        assertSame(existente, resultado);
        assertEquals("Servico Atualizado", resultado.getNome());
        assertEquals("Descricao Atualizada", resultado.getDescricao());
        assertEquals(0, new BigDecimal("150.00").compareTo(resultado.getPrecoBase()));
        verify(repository).save(existente);
    }

    @Test
    @DisplayName("Deve listar servicos")
    void deveListarServicos() {
        List<Servico> servicos = List.of(TestFixtures.servico(1L), TestFixtures.servico(2L));
        ListarServicoUseCase useCase = new ListarServicoUseCase(repository);

        when(repository.findAll()).thenReturn(servicos);

        List<Servico> resultado = useCase.executar();

        assertSame(servicos, resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("Deve excluir servico existente")
    void deveExcluirServicoExistente() {
        ExcluirServicoUseCase useCase = new ExcluirServicoUseCase(repository, buscarServicoPorIdUseCase);
        Servico servico = TestFixtures.servico(1L);

        when(buscarServicoPorIdUseCase.executar(1L)).thenReturn(servico);

        useCase.executar(1L);

        verify(buscarServicoPorIdUseCase).executar(1L);
        verify(repository).deleteById(1L);
    }
}
