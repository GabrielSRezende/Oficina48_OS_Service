package br.com.oficina48.domain.repository;

import java.util.List;
import java.util.Optional;

import br.com.oficina48.domain.model.Peca;

public interface PecaRepository {

    Peca salvar(Peca peca);
    Optional<Peca> buscarPorId(Long id);
    Optional<Peca> buscarPorNome(String nome);
    List<Peca> listarTodos();
    void deletar(Long id);
    Boolean existe(Peca peca);
}
