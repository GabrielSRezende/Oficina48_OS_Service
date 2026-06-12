package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.ItemQuantidadeInput;
import br.com.oficina48.application.usecase.insumo.BuscarInsumoPorIdUseCase;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.model.ItemInsumo;
import br.com.oficina48.domain.model.OrdemServico;

import java.math.BigDecimal;
import java.util.List;

public class AdicionarInsumosOrdemServicoUseCase {

    private final BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    public AdicionarInsumosOrdemServicoUseCase(BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        this.buscarInsumoPorIdUseCase = buscarInsumoPorIdUseCase;
    }

    public void executar(OrdemServico ordem, List<ItemQuantidadeInput> itens) {
        for (ItemQuantidadeInput itemInput : itens) {
            Insumo insumo = buscarInsumoPorIdUseCase.executar(itemInput.id());

            var existente = ordem.getItensInsumo().stream()
                    .filter(it -> it.getInsumo().getId().equals(itemInput.id()))
                    .findFirst();

            if (existente.isPresent()) {
                ItemInsumo item = existente.get();
                item.setQuantidade(item.getQuantidade().add(BigDecimal.valueOf(itemInput.quantidade())));
                item.setValorUnitario(insumo.getPrecoUnitario());
            } else {
                ordem.adicionarInsumo(insumo, BigDecimal.valueOf(itemInput.quantidade()));
            }
        }
    }
}
