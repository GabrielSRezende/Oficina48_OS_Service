package br.com.oficina48.domain.repository;

import java.util.List;
import java.util.Optional;

import br.com.oficina48.domain.model.Insumo;

public interface InsumoRepository {

    Insumo salvar(Insumo insumo);
    Optional<Insumo> buscarPorId(Long id);
    Optional<Insumo> buscarPorNome(String nome);
    List<Insumo> listarTodos();
    void deletar(Long id);
    Boolean existe(Insumo insumo);
}
