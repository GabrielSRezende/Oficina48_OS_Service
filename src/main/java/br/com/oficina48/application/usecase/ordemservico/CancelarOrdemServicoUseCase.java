package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

public class CancelarOrdemServicoUseCase {

    private static final Logger log =
            LoggerFactory.getLogger(CancelarOrdemServicoUseCase.class);

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final OrdemServicoRepository repository;

    public CancelarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {

        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
    }

    @Transactional
    public void executar(Long id) {

        OrdemServico os =
                buscarOrdemServicoPorIdUseCase.executar(id);

        StatusOrdemServico statusAnterior =
                os.getStatus();

        LocalDateTime entradaNoStatus =
                os.getDataUltimaAlteracao() != null
                        ? os.getDataUltimaAlteracao()
                        : os.getDataAbertura();

        os.cancelar();

        repository.salvar(os);

        long duracaoMs =
                Duration.between(
                        entradaNoStatus,
                        LocalDateTime.now()
                ).toMillis();

        MDC.put("ordemId", String.valueOf(os.getId()));
        MDC.put("statusAnterior", statusAnterior.name());
        MDC.put("status", os.getStatus().name());
        MDC.put("duracaoMs", String.valueOf(duracaoMs));

        log.info("ordem_status_alterado");

        MDC.clear();
    }
}