package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.*;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.messaging.event.*;
import org.springframework.transaction.annotation.Transactional;

public class TratarFalhaExecutionUseCase {

    private final OrdemServicoRepository repository;

    public TratarFalhaExecutionUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void executar(FalhaConsumerEvent evento) {
        var os = repository.buscarPorSagaId(evento.sagaId())
                .orElseThrow(() -> new BusinessException(
                        "Ordem de serviço com sagaId [%s] não encontrada".formatted(evento.sagaId())));

        if (evento.ordemServicoId() != null && !evento.ordemServicoId().equals(os.getId())) {
            throw new BusinessException(
                    "Evento de falha inconsistente para sagaId [%s] e ordemServicoId [%s]"
                            .formatted(evento.sagaId(), evento.ordemServicoId()));
        }

        final var motivoErro = MotivoErroExecution.valueOf(evento.motivoErro());

        switch (motivoErro) {
            case DIAGNOSTICO_REJEITADO_PELO_CLIENTE, INSUMOS_INSUFICIENTES ->
                os.setStatus(StatusOrdemServico.CANCELADA);
            case ORDEM_SERVICO_NAO_ENCONTRADA, SAGA_INVALIDA_OU_OBSOLETA, EQUIPAMENTO_DIAGNOSTICO_OFFLINE, EXECUCAO_FALHOU_CONEXAO_REDE, STATUS_INVALIDO_PARA_OPERACAO ->
                os.setStatus(StatusOrdemServico.RECEBIDA);
            default ->
                os.setStatus(StatusOrdemServico.RECEBIDA);
        }

        os.setMotivoErro(motivoErro);

        repository.salvar(os);
    }
}
