package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.ItemOrcamentoDto;
import br.com.oficina48.application.dto.OrcamentoArquivoDto;
import br.com.oficina48.application.usecase.orcamento.GerarOrcamentoArquivoUseCase;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.OrdemServico;

import java.math.BigDecimal;

public class GerarOrcamentoArquivoOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final GerarOrcamentoArquivoUseCase gerarOrcamentoArquivoUseCase;

    public GerarOrcamentoArquivoOrdemServicoUseCase(BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, GerarOrcamentoArquivoUseCase gerarOrcamentoArquivoUseCase) {
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.gerarOrcamentoArquivoUseCase = gerarOrcamentoArquivoUseCase;
    }

    public void executar(Long ordemServicoId) {

        OrdemServico ordem = buscarOrdemServicoPorIdUseCase.executar(ordemServicoId);
        Cliente cliente = ordem.getVeiculo().getCliente();

        OrcamentoArquivoDto dto = montarOrcamento(ordem, cliente);

        gerarOrcamentoArquivoUseCase.gerar(dto);
    }

    private OrcamentoArquivoDto montarOrcamento(OrdemServico ordem, Cliente cliente) {

        return new OrcamentoArquivoDto(
                ordem.getId(),
                cliente.getNome(),
                ordem.getItensServico().stream()
                        .map(i -> new ItemOrcamentoDto(
                                i.getServico().getNome(),
                                BigDecimal.valueOf(i.getQuantidade()),
                                i.getValorUnitario(),
                                i.getValorUnitario()
                                        .multiply(BigDecimal.valueOf(i.getQuantidade()))
                        ))
                        .toList(),
                ordem.getItensPeca().stream()
                        .map(i -> new ItemOrcamentoDto(
                                i.getPeca().getNome(),
                                BigDecimal.valueOf(i.getQuantidade()),
                                i.getValorUnitario(),
                                i.getValorUnitario()
                                        .multiply(BigDecimal.valueOf(i.getQuantidade()))
                        ))
                        .toList(),
                ordem.getItensInsumo().stream()
                        .map(i -> new ItemOrcamentoDto(
                                i.getInsumo().getNome(),
                                i.getQuantidade(),
                                i.getValorUnitario(),
                                i.getValorUnitario()
                                        .multiply(i.getQuantidade())
                        ))
                        .toList(),
                ordem.calcularOrcamento()
        );
    }
}
