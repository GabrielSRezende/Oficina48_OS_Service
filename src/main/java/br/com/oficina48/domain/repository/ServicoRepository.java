package br.com.oficina48.domain.repository;

import br.com.oficina48.domain.model.Servico;

import java.util.List;
import java.util.Optional;

public interface ServicoRepository {

    List<Servico> findAll();
    Servico save(Servico servico);
    Optional<Servico> findById(Long id);
    Optional<Servico> buscarPorNome(String nome);
    void deleteById(Long id);
}
