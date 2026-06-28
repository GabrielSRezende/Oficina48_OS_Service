package br.com.oficina48.domain.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public interface MotivoErro<T extends Enum<T>> {

    String getMensagem();

    T getType();

    String name();

    T getByName(String name);

}
