package br.com.oficina48.domain.repository;

import br.com.oficina48.domain.model.Perfil;

import java.util.List;
import java.util.Optional;

public interface PerfilRepository {

    Perfil salvar(Perfil perfil);
    Optional<Perfil> buscarPorId(Long id);
    List<Perfil> listarTodos();
    void deletar(Long id);
}

