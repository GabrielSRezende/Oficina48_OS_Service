package br.com.oficina48;

import br.com.oficina48.application.dto.AdicionarItensRequest;
import br.com.oficina48.application.dto.ItemQuantidadeRequest;
import br.com.oficina48.application.dto.OrdemServicoRequest;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.enums.TipoItemOrdemServico;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class MockOrdemServicoFactory {

    public OrdemServicoRequest mockOrdemServicoRequest(Veiculo veiculo, List<OrdemServicoRequest.ItemRequest> servicos, List<OrdemServicoRequest.ItemRequest> pecas, List<OrdemServicoRequest.ItemRequest> insumos) {
        return new OrdemServicoRequest(veiculo.getId(), 
            servicos != null ? servicos : List.of(),
            pecas != null ? pecas : List.of(), 
            insumos != null ? insumos : List.of(), 
            null);
    }

    public OrdemServicoRequest.ItemRequest mockItemRequest(Long id, BigDecimal quantidade) {
        return  new OrdemServicoRequest.ItemRequest(id, quantidade);
    }

    public OrdemServico mockOrdemServico(Veiculo veiculo) {
        OrdemServico ordemServico =  new OrdemServico();
        ordemServico.setVeiculo(veiculo);
        ordemServico.setStatus(StatusOrdemServico.RECEBIDA);
        ordemServico.setDataAbertura(LocalDateTime.now());
        return ordemServico;
    }

    public AdicionarItensRequest mockAdicionarItensRequest(TipoItemOrdemServico tipo, List<ItemQuantidadeRequest> itens) {
        return new AdicionarItensRequest(tipo, itens);
    }

    public static ItemQuantidadeRequest mockItemQuantidadeRequest(Long id, double quantidade) {
        return new ItemQuantidadeRequest(id, quantidade);
    }

}
