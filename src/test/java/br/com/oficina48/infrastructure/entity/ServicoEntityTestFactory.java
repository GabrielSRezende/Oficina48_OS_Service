package br.com.oficina48.infrastructure.entity;

import java.math.BigDecimal;

public class ServicoEntityTestFactory {

    public static ServicoEntity criarServicoEntity(Long id, String nome, String descricao, BigDecimal precoBase) {
        return new ServicoEntity(id, nome, descricao, precoBase);
    }

}