package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.*;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class FinalizarOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(FinalizarOrdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;
    private final SqsProducer sqsProducer;

    public FinalizarOrdemServicoUseCase(OrdemServicoRepository repository, BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, SqsProducer sqsProducer) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(Long id) {
        finalizar(buscarOrdemServicoPorIdUseCase.executar(id), null);
    }

    @Transactional
    public void executar(ExecucaoFinalizadaEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());

        if (os.possuiEventoSagaDuplicado(evento.eventId())) {
            log.info("evento_saga_duplicado_ignorado ordemId={} sagaId={} eventId={}",
                    os.getId(), os.getSagaId(), evento.eventId());
            return;
        }

        if (!os.estaNaEtapaSaga(StatusSagaOrdemServico.EXECUCAO_SOLICITADA)) {
            log.warn("evento_saga_fora_de_ordem ordemId={} sagaId={} eventId={} sagaStatus={}",
                    os.getId(), os.getSagaId(), evento.eventId(), os.getSagaStatus());
            return;
        }

        finalizar(os, evento.eventId());
    }

    private void finalizar(OrdemServico os, String eventId) {
        StatusOrdemServico statusAnterior = os.getStatus();

        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracao() != null
                ? os.getDataUltimaAlteracao()
                : os.getDataAbertura();

        os.finalizar();

        if (eventId != null) {
            os.finalizarSaga(eventId);
        } else if (os.estaNaEtapaSaga(StatusSagaOrdemServico.EXECUCAO_SOLICITADA)) {
            os.finalizarSaga("manual-" + os.getId() + "-" + System.nanoTime());
        }

        repository.salvar(os);

        try {
            sqsProducer.enviarFaturamentoSolicitado(montarEvento(os));
        } catch (RuntimeException ex) {
            os.marcarSagaComFalha("Falha ao publicar diagnostico-solicitado");
            repository.salvar(os);
            throw ex;
        }

        long duracaoMs = Duration.between(entradaNoStatus, LocalDateTime.now()).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("sagaId", os.getSagaId());
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        if (os.getSagaStatus() != null) {
            MDC.put("sagaStatus", os.getSagaStatus().name());
        }
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }

    private FaturamentoSolicitadoEvent montarEvento(OrdemServico os) {
        return new FaturamentoSolicitadoEvent(
                os.getSagaId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                os.getId(),
                os.getVeiculo().getId(),
                os.getVeiculo().getPlaca(),

                os.getItensServico().stream()
                        .map(i -> new ItemFaturamentoEvent(
                                i.getServico().getNome(),
                                BigDecimal.valueOf(i.getQuantidade()),
                                i.getValorUnitario(),
                                i.getValorUnitario()
                                        .multiply(
                                                BigDecimal.valueOf(
                                                        i.getQuantidade()
                                                )
                                        )
                        ))
                        .toList(),

                os.getItensPeca().stream()
                        .map(i -> new ItemFaturamentoEvent(
                                i.getPeca().getNome(),
                                BigDecimal.valueOf(i.getQuantidade()),
                                i.getValorUnitario(),
                                i.getValorUnitario()
                                        .multiply(
                                                BigDecimal.valueOf(
                                                        i.getQuantidade()
                                                )
                                        )
                        ))
                        .toList(),

                os.getItensInsumo().stream()
                        .map(i -> new ItemFaturamentoEvent(
                                i.getInsumo().getNome(),
                                i.getQuantidade(),
                                i.getValorUnitario(),
                                i.getValorUnitario()
                                        .multiply(
                                                i.getQuantidade()
                                        )
                        ))
                        .toList(),

                os.calcularOrcamento()
        );
    }
}
