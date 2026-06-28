package br.com.oficina48.domain.repository;

import br.com.oficina48.domain.model.OrdemServico;

import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository {

    OrdemServico salvar(OrdemServico ordemServico);

    List<OrdemServico> listarTodas();

    List<OrdemServico> listarAtivasOrdenadas();

    Optional<OrdemServico> buscarPorId(Long id);

    List<OrdemServico> buscarTodasOSCliente(Long usuarioId);

    Optional<OrdemServico> buscarPorIdEUsuario(Long ordemServicoId, Long usuarioId);

    void deletar(Long id);
}
