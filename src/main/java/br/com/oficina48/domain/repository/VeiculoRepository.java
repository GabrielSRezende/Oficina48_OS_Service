package br.com.oficina48.domain.repository;

import br.com.oficina48.domain.model.Veiculo;

import java.util.List;
import java.util.Optional;

public interface VeiculoRepository {

    Veiculo salvar(Veiculo veiculo);
    Optional<Veiculo> buscarPorId(Long id);
    Optional<Veiculo> buscarPorPlaca(String placa);
    List<Veiculo> buscarPorClienteId(Long clienteId);
    List<Veiculo> listarTodos();
    void deletar(Long id);
    
}
