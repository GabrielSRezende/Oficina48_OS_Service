package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.ItemQuantidadeInput;
import br.com.oficina48.application.usecase.servico.BuscarServicoPorIdUseCase;
import br.com.oficina48.domain.model.ItemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Servico;

import java.util.List;

public class AdicionarServicosOrdemServicoUseCase {

    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;

    public AdicionarServicosOrdemServicoUseCase(BuscarServicoPorIdUseCase buscarServicoPorIdUseCase) {
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
    }

    public void executar(OrdemServico ordem, List<ItemQuantidadeInput> itens) {
        for (ItemQuantidadeInput itemInput : itens) {
            Servico servico = buscarServicoPorIdUseCase.executar(itemInput.id());

            // verifica se já existe
            var existente = ordem.getItensServico().stream()
                    .filter(it -> it.getServico().getId().equals(itemInput.id()))
                    .findFirst();

            if (existente.isPresent()) {
                ItemServico item = existente.get();
                item.setQuantidade(item.getQuantidade() + itemInput.quantidade().intValue()); // soma quantidade
                item.setValorUnitario(servico.getPrecoBase()); // atualiza valor unitário se necessário
            } else {
                ordem.adicionarServico(servico, itemInput.quantidade().intValue());
            }
        }
    }
}
