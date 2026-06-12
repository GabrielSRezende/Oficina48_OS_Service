package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;

public class ValidarClientesComMesmoUsuarioUseCase {

    private final ClienteRepository repository;

    public ValidarClientesComMesmoUsuarioUseCase(
            ClienteRepository repository
    ) {
        this.repository = repository;
    }

    public void executar(Long usuarioId) {
        boolean usuarioJaVinculado = repository.listarTodos().stream()
                .anyMatch(c ->
                        c.getUsuario() != null &&
                                c.getUsuario().getId().equals(usuarioId)
                );

        if (usuarioJaVinculado) {
            throw new BusinessException(
                    "Usuário já possui um cliente vinculado"
            );
        }
    }
}
