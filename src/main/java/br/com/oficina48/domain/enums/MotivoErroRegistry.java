package br.com.oficina48.domain.enums;

import java.util.List;

public final class MotivoErroRegistry {

    private static final List<Class<? extends Enum<?>>> TIPOS_MOTIVO_ERRO = List.of(
            MotivoErroBilling.class,
            MotivoErroExecution.class
    );

    private MotivoErroRegistry() {
    }

    public static MotivoErro<?> valueOf(String name) {
        String motivoNormalizado = name.trim().toUpperCase();

        for (Class<? extends Enum<?>> tipo : TIPOS_MOTIVO_ERRO) {
            try {
                Enum<?> valor = Enum.valueOf((Class) tipo, motivoNormalizado);
                return (MotivoErro<?>) valor;
            } catch (IllegalArgumentException ignored) {
            }
        }

        throw new IllegalArgumentException("MotivoErro inválido: " + name);
    }
}
