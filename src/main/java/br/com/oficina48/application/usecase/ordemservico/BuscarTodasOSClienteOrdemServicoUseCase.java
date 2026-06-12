package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

import java.util.List;

public class BuscarTodasOSClienteOrdemServicoUseCase {

    private final BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase;
    private final OrdemServicoRepository repository;

    public BuscarTodasOSClienteOrdemServicoUseCase(BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase, OrdemServicoRepository repository) {
        this.buscarUsuarioPorEmailUseCase = buscarUsuarioPorEmailUseCase;
        this.repository = repository;
    }

    public List<OrdemServico> executar(String usuarioLogin) {
        long usuarioId = buscarUsuarioPorEmailUseCase.executar(usuarioLogin).getId();
        return repository.buscarTodasOSCliente(usuarioId);
    }
}
