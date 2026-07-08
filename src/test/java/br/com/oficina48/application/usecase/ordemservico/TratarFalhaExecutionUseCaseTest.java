package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.FalhaConsumerEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TratarFalhaExecutionUseCaseTest {

    @Test
    void deveBuscarOSPorSagaIdEReverterStatusConformeMotivoErro() {
        OrdemServicoRepository repository = mock(OrdemServicoRepository.class);
        TratarFalhaExecutionUseCase useCase = new TratarFalhaExecutionUseCase(repository);

        OrdemServico os = new OrdemServico();
        os.setId(42L);
        os.setSagaId("saga-1");
        os.setStatus(StatusOrdemServico.EM_EXECUCAO);
        os.setDataAbertura(LocalDateTime.now().minusHours(2));
        when(repository.buscarPorSagaId("saga-1")).thenReturn(Optional.of(os));

        FalhaConsumerEvent evento = new FalhaConsumerEvent(
                "saga-1",
                LocalDateTime.now(),
                42L,
                StatusOrdemServico.EM_EXECUCAO,
                "ORDEM_SERVICO_NAO_ENCONTRADA"
        );

        useCase.executar(evento);

        assertEquals(StatusOrdemServico.RECEBIDA, os.getStatus());
        assertEquals("ORDEM_SERVICO_NAO_ENCONTRADA", os.getMotivoErro().name());
        verify(repository).buscarPorSagaId("saga-1");
        verify(repository).salvar(any(OrdemServico.class));
    }
}
