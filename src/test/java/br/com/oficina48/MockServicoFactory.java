package br.com.oficina48;

import br.com.oficina48.application.dto.ServicoRequest;
import br.com.oficina48.domain.model.Servico;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class MockServicoFactory {

    public ServicoRequest mockServicoRequest(String nome, String descricao, BigDecimal precoBase) {
        return new ServicoRequest(nome, descricao, precoBase);
    }

    public List<Servico> mockServicos() {
        return Arrays.asList(
                mockServico(1L, "Nome 1", "Descrição 1", new BigDecimal(20)),
                mockServico(2L, "Nome 2", "Descrição 2", new BigDecimal(160.40)),
                mockServico(3L, "Nome 3", "Descrição 3", new BigDecimal(98.50))
        );
    }

    public Servico mockServico(Long id, String nome, String descricao, BigDecimal precoBase) {
        return new Servico(id, nome, descricao, precoBase);
    }

    public Servico mockServico(Long id, ServicoRequest request) {
        return new Servico(id, request.nome(), request.descricao(), request.precoBase());
    }

}
