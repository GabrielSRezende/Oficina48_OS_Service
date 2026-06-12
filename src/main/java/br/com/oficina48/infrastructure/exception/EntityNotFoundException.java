package br.com.oficina48.infrastructure.exception;

public class EntityNotFoundException extends BusinessException {

    public EntityNotFoundException(String mensagem, Long valor) {
        super(String.format(mensagem, valor));
    }

    public EntityNotFoundException(String mensagem, Long valor, Long valor2) {
        super(String.format(mensagem, valor, valor2));
    }

    public EntityNotFoundException(String mensagem, String valor) {
        super(String.format(mensagem, valor));
    }

    public EntityNotFoundException(String message) {
        super(message);
    }
}