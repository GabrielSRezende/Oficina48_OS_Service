package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.event.FaturamentoConcluidoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public class EntregarOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(EntregarOrdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;

    public EntregarOrdemServicoUseCase(OrdemServicoRepository repository, BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
    }

    @Transactional
    public void executar(Long id) {
        entregar(buscarOrdemServicoPorIdUseCase.executar(id));
    }

    @Transactional
    public void executar(FaturamentoConcluidoEvent evento) {
        entregar(buscarOrdemServicoPorIdUseCase.executar(evento.ordemServicoId()));
    }

    private void entregar(OrdemServico os) {
        StatusOrdemServico statusAnterior = os.getStatus();

        LocalDateTime entradaNoStatus = os.getDataUltimaAlteracaoOuAbertura();

        os.entregar();
        repository.salvar(os);

        long duracaoMs = Duration.between(entradaNoStatus.atZone(DateUtils.DEFAULT_ZONE_ID), ZonedDateTime.now(DateUtils.DEFAULT_ZONE_ID)).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));
        log.info("ordem_status_alterado");
        MDC.clear();
    }
}
