package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import org.springframework.transaction.annotation.Transactional;

public class FinalizarDiagnosticoOrdemServicoUseCase {

    private final OrdemServicoRepository repository;
    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;

    public FinalizarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {

        this.repository = repository;
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
    }

    @Transactional
    public void executar(Long ordemServicoId) {

        OrdemServico os =
                buscarOrdemServicoPorIdUseCase.executar(
                        ordemServicoId);

        os.aguardarAprovacao();

        repository.salvar(os);
    }
}
