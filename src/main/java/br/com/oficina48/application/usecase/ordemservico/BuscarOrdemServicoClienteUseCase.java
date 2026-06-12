package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

public class BuscarOrdemServicoClienteUseCase {

    private final BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase;
    private final OrdemServicoRepository repository;

    public BuscarOrdemServicoClienteUseCase(BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase, OrdemServicoRepository repository) {
        this.buscarUsuarioPorEmailUseCase = buscarUsuarioPorEmailUseCase;
        this.repository = repository;
    }

    public OrdemServico executar(Long ordemId, String usuarioLogin) {

        long usuarioId = buscarUsuarioPorEmailUseCase.executar(usuarioLogin).getId();

        return repository
                .buscarPorIdEUsuario(ordemId, usuarioId)
                .orElseThrow(() ->
                        new EntityNotFoundException("OS com id [%s] e userId [%s] não encontrada ou acesso negado", ordemId, usuarioId)
                );
    }
}
