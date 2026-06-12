package br.com.oficina48.infrastructure.exception;

import java.util.Optional;

public class EntityAlreadyExistsException extends BusinessException {

    private final String value;

    public EntityAlreadyExistsException(String message, String value) {
        super(message);
        this.value = value;
    }

    @Override
    public String getMessage() {
        if (Optional.ofNullable(value).isPresent()) {
            return String.format(super.getMessage(), value);
        }
        return super.getMessage();
    }
}