package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.ItemOrcamentoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class FinalizarDiagnosticoOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(FinalizarDiagnosticoOrdemServicoUseCase.class);

    private final OrdemServicoRepository repository;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final SqsProducer sqsProducer;

    public FinalizarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {

        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
    }

    @Transactional
    public void executar(DiagnosticoFinalizadoEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());

        if (os.possuiEventoSagaDuplicado(evento.eventId())) {
            log.info("evento_saga_duplicado_ignorado ordemId={} sagaId={} eventId={}",
                    os.getId(), os.getSagaId(), evento.eventId());
            return;
        }

        if (!os.estaNaEtapaSaga(StatusSagaOrdemServico.DIAGNOSTICO_SOLICITADO)) {
            log.warn("evento_saga_fora_de_ordem ordemId={} sagaId={} eventId={} sagaStatus={}",
                    os.getId(), os.getSagaId(), evento.eventId(), os.getSagaStatus());
            return;
        }

        os.aguardarAprovacao();
        os.marcarOrcamentoSolicitado(evento.eventId());
        repository.salvar(os);

        try {
            sqsProducer.enviarOrcamentoSolicitado(montarEvento(os));
        } catch (RuntimeException ex) {
            os.marcarSagaComFalha("Falha ao publicar orcamento-solicitado");
            repository.salvar(os);
            throw ex;
        }
    }

    private OrcamentoSolicitadoEvent montarEvento(
            OrdemServico os) {

        return new OrcamentoSolicitadoEvent(
                os.getSagaId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(),
                os.getId(),
                os.getVeiculo().getId(),
                os.getVeiculo().getPlaca(),

                os.getItensServico().stream()
                        .map(i -> new ItemOrcamentoEvent(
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
                        .map(i -> new ItemOrcamentoEvent(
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
                        .map(i -> new ItemOrcamentoEvent(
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
