package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.OrdemServicoInput;
import br.com.oficina48.application.usecase.insumo.BuscarInsumoPorIdUseCase;
import br.com.oficina48.application.usecase.peca.BuscarPecaPorIdUseCase;
import br.com.oficina48.application.usecase.servico.BuscarServicoPorIdUseCase;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.StatusSagaOrdemServico;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class CriarOrdemServicoUseCase {

    private static final Logger log = LoggerFactory.getLogger(CriarOrdemServicoUseCase.class);

    private final OrdemServicoRepository repository;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;
    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;
    private final BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;
    private final BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    public CriarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase,
            BuscarServicoPorIdUseCase buscarServicoPorIdUseCase,
            BuscarPecaPorIdUseCase buscarPecaPorIdUseCase,
            BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        this.repository = repository;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
        this.buscarPecaPorIdUseCase = buscarPecaPorIdUseCase;
        this.buscarInsumoPorIdUseCase = buscarInsumoPorIdUseCase;
    }

    @Transactional
    public OrdemServico executar(OrdemServicoInput request) {
        Veiculo veiculo = this.buscarVeiculoPorIdUseCase.executar(request.veiculoId());

        OrdemServico ordem = new OrdemServico();
        ordem.setVeiculo(veiculo);
        ordem.setObservacoes(request.observacoes());
        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        ordem.setSagaStatus(StatusSagaOrdemServico.PENDENTE);
        ordem.setDataAbertura(LocalDateTime.now());

        if (request.servicos() != null) {
            for (var item : request.servicos()) {
                Servico servico = this.buscarServicoPorIdUseCase.executar(item.id());
                ordem.adicionarServico(servico, item.quantidade().intValue());
            }
        }

        if (request.pecas() != null) {
            for (var item : request.pecas()) {
                Peca peca = this.buscarPecaPorIdUseCase.executar(item.id());
                peca.baixarEstoque(item.quantidade().intValue());
                ordem.adicionarPeca(peca, item.quantidade().intValue());
            }
        }

        if (request.insumos() != null) {
            for (var item : request.insumos()) {
                Insumo insumo = this.buscarInsumoPorIdUseCase.executar(item.id());
                insumo.baixarEstoque(item.quantidade());
                ordem.adicionarInsumo(insumo, item.quantidade());
            }
        }

        OrdemServico ordemSalva = this.repository.salvar(ordem);

        MDC.put("ordemId", String.valueOf(ordemSalva.getId()));
        MDC.put("veiculoId", String.valueOf(veiculo.getId()));
        MDC.put("status", ordemSalva.getStatus().name());
        MDC.put("sagaStatus", ordemSalva.getSagaStatus().name());
        MDC.put("totalServicos", String.valueOf(ordemSalva.getItensServico().size()));
        MDC.put("totalPecas", String.valueOf(ordemSalva.getItensPeca().size()));
        log.info("ordem_criada");
        MDC.clear();

        return ordemSalva;
    }
}
