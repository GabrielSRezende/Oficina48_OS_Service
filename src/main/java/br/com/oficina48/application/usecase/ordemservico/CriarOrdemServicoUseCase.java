package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.OrdemServicoInput;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.UUID;

public class CriarOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(CriarOrdemServicoUseCase.class);

    private final OrdemServicoRepository repository;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;

    public CriarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase) {
        this.repository = repository;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
    }

    @Transactional
    public OrdemServico executar(OrdemServicoInput request) {
        Veiculo veiculo = this.buscarVeiculoPorIdUseCase.executar(request.veiculoId());

        OrdemServico ordem = new OrdemServico();
        ordem.setVeiculo(veiculo);
        ordem.setObservacoes(request.observacoes());
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        ordem.setDataAbertura(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
        ordem.setSagaId(UUID.randomUUID().toString());

        OrdemServico ordemSalva = this.repository.salvar(ordem);

        MDC.put("ordemId", String.valueOf(ordemSalva.getId()));
        MDC.put("veiculoId", String.valueOf(veiculo.getId()));
        MDC.put("status", ordemSalva.getStatus().name());
        log.info("ordem_criada");
        MDC.clear();

        return ordemSalva;
    }

    @Transactional
    public OrdemServico executar(OrdemServico baseOrdemServico) {
        OrdemServico ordem = new OrdemServico(baseOrdemServico);
        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        ordem.setSagaId(UUID.randomUUID().toString());
        ordem.setDataAbertura(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
        ordem.setDataUltimaAlteracao(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));

        OrdemServico ordemSalva = this.repository.salvar(ordem);

        MDC.put("ordemId", String.valueOf(ordemSalva.getId()));
        MDC.put("status", ordemSalva.getStatus().name());
        log.info("ordem_criada");
        MDC.clear();

        return ordemSalva;
    }
}
