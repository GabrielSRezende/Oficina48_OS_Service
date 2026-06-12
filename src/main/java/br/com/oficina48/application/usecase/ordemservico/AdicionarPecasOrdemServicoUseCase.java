package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.ItemQuantidadeInput;
import br.com.oficina48.application.usecase.peca.BuscarPecaPorIdUseCase;
import br.com.oficina48.domain.model.ItemPeca;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Peca;

import java.util.List;

public class AdicionarPecasOrdemServicoUseCase {

    private final BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;

    public AdicionarPecasOrdemServicoUseCase(BuscarPecaPorIdUseCase buscarPecaPorIdUseCase) {
        this.buscarPecaPorIdUseCase = buscarPecaPorIdUseCase;
    }

    public void executar(OrdemServico ordem, List<ItemQuantidadeInput> itens) {
        for (ItemQuantidadeInput itemInput : itens) {
            Peca peca = buscarPecaPorIdUseCase.executar(itemInput.id());

            var existente = ordem.getItensPeca().stream()
                    .filter(it -> it.getPeca().getId().equals(itemInput.id()))
                    .findFirst();

            if (existente.isPresent()) {
                ItemPeca item = existente.get();
                item.setQuantidade(item.getQuantidade() + itemInput.quantidade().intValue());
                item.setValorUnitario(peca.getPreco());
            } else {
                ordem.adicionarPeca(peca, itemInput.quantidade().intValue());
            }
        }
    }
}
