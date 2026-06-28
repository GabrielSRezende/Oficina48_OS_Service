package br.com.oficina48.domain.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum MotivoErroExecution implements MotivoErro<MotivoErroExecution> {

    ORDEM_SERVICO_NAO_ENCONTRADA("A ordem de serviço não foi encontrada."),
    SAGA_INVALIDA_OU_OBSOLETA("A transação da Saga está inválida ou expirou."),
    EQUIPAMENTO_DIAGNOSTICO_OFFLINE("O scanner de diagnóstico não respondeu a tempo."),
    EXECUCAO_FALHOU_CONEXAO_REDE("Falha de comunicação entre os microsserviços OSS e ES."),
    STATUS_INVALIDO_PARA_OPERACAO("A ordem de serviço não está no status correto para esta ação."),
    DIAGNOSTICO_REJEITADO_PELO_CLIENTE("Cliente rejeitou o diagnostico"),
    INSUMOS_INSUFICIENTES("Os insumos para esse serviço são insuficientes");

    private final String mensagem;

    MotivoErroExecution(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getMensagem() {
        return this.mensagem;
    }

    @Override
    public MotivoErroExecution getType() {
        return this;
    }

    @Override
    public MotivoErroExecution getByName(String name) {
        if (name == null) {
            return null;
        }
        return LOOKUP.get(name.toUpperCase().trim());
    }

    private static final Map<String, MotivoErroExecution> LOOKUP = Arrays.stream(values())
            .collect(Collectors.toMap(MotivoErroExecution::name, Function.identity()));
}
