package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.ItemOrcamentoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

public class FinalizarDiagnosticoOrdemServicoUseCase {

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
    public void executar(Long ordemServicoId) {

        OrdemServico os =
                buscarOrdemServicoPorIdUseCase.executar(
                        ordemServicoId);

        os.aguardarAprovacao();

        repository.salvar(os);

        sqsProducer.enviarOrcamentoSolicitado(
                montarEvento(os)
        );
    }

    private OrcamentoSolicitadoEvent montarEvento(
            OrdemServico os) {

        return new OrcamentoSolicitadoEvent(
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
