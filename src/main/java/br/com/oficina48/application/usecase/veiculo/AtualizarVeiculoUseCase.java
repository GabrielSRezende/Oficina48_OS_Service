package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.InvalidFieldException;

public class AtualizarVeiculoUseCase {

    private final VeiculoRepository repository;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;

    public AtualizarVeiculoUseCase(VeiculoRepository repository, BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase) {
        this.repository = repository;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
    }

    private static final String PLACA_REGEX = "^[A-Z]{3}-?\\d{4}$|^[A-Z]{3}\\d[A-Z]\\d{2}$";
    private boolean isPlacaValida(String placa) {
        return placa != null && placa.matches(PLACA_REGEX);
    }

    public Veiculo executar(Long id, Veiculo veiculo) {
        if (!isPlacaValida(veiculo.getPlaca())) {
            throw new InvalidFieldException("A placa deve estar no formato ABC-1234 ou ABC1D23", veiculo.getPlaca());
        }

        Veiculo veiculoEncontrado = buscarVeiculoPorIdUseCase.executar(id);
        veiculoEncontrado.atualizarDados(veiculo.getMarca(), veiculo.getModelo(), veiculo.getAno(), veiculo.getPlaca(), veiculo.getCor(), veiculo.getCombustivel(), veiculo.getQuilometragem(), veiculo.getRenavam(), veiculo.getCliente());
        return repository.salvar(veiculoEncontrado);
    }
}
