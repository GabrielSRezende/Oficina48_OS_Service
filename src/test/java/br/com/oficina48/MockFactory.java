package br.com.oficina48;

import br.com.oficina48.application.dto.OrdemServicoRequest;
import br.com.oficina48.domain.model.Veiculo;

public class MockFactory {

    private MockFactory() {
    }

    public static OrdemServicoRequest mockOrdemServicoRequest(Veiculo veiculo, String observacoes) {
        return new OrdemServicoRequest(veiculo.getId(), observacoes);
    }
}
