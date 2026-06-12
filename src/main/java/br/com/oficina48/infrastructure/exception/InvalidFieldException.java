package br.com.oficina48.infrastructure.exception;

public class InvalidFieldException extends BusinessException {

  private final String campo;

  public InvalidFieldException(String campo, String mensagem) {
    super(String.format("Erro no campo '%s': %s", campo, mensagem));
    this.campo = campo;
  }

  public String getCampo() {
    return campo;
  }
}