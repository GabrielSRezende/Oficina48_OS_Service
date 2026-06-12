package br.com.oficina48.application.usecase.veiculo;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.InvalidFieldException;

public class CriarVeiculoUseCase {
    private final VeiculoRepository repository;

    public CriarVeiculoUseCase(VeiculoRepository repository) {
        this.repository = repository;
    }

    private static final String PLACA_REGEX = "^[A-Z]{3}-?\\d{4}$|^[A-Z]{3}\\d[A-Z]\\d{2}$";
    private boolean isPlacaValida(String placa) {
        return placa != null && placa.matches(PLACA_REGEX);
    }

    public Veiculo executar(Veiculo veiculo) {
        if (!isPlacaValida(veiculo.getPlaca())) {
            throw new InvalidFieldException("A placa deve estar no formato ABC-1234 ou ABC1D23", veiculo.getPlaca());
        }

        if (repository.buscarPorPlaca(veiculo.getPlaca()).isPresent()) {
            throw new EntityAlreadyExistsException("Já existe um veículo cadastrado com esta placa [%s].", veiculo.getPlaca());
        }
        return this.repository.salvar(veiculo);
    }
}
