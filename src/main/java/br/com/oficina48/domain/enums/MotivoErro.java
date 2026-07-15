package br.com.oficina48.domain.enums;

public interface MotivoErro<T extends Enum<T>> {

    String getMensagem();

    String name();

}
