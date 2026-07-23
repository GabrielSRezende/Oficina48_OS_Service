package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.application.service.OrcamentoTotalCalculatorService;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.DiagnosticoFinalizadoEvent;
import br.com.oficina48.infrastructure.messaging.event.OrcamentoSolicitadoEvent;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;

public class FinalizarDiagnosticoOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(FinalizarDiagnosticoOrdemServicoUseCase.class);

    private final OrdemServicoRepository repository;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final SqsProducer sqsProducer;
    private final OrcamentoTotalCalculatorService calculatorService;

    public FinalizarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer,
            OrcamentoTotalCalculatorService calculatorService) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.sqsProducer = sqsProducer;
        this.calculatorService = calculatorService;
    }

    @Transactional
    public void executar(DiagnosticoFinalizadoEvent evento) {
        OrdemServico os = buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId());

        os.aguardarAprovacao();

        os.setValorOrcamento(calculatorService.calcular(
                evento.insumos(),
                evento.pecas(),
                evento.servicos()
        ));

        repository.salvar(os);

        try {
            sqsProducer.enviarOrcamentoSolicitado(new OrcamentoSolicitadoEvent(
                    os.getSagaId(),
                    LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID),
                    os.getId(),
                    os.getVeiculo().getId(),
                    os.getVeiculo().getPlaca(),
                    os.getValorOrcamento(),
                    evento.insumos(),
                    evento.pecas(),
                    evento.servicos()
            ));
        } catch (RuntimeException ex) {
            repository.salvar(os);
            throw ex;
        }
    }
}
