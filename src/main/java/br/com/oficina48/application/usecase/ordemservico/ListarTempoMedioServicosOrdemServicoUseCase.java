package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.ServicoTempoMedioResponse;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

import java.time.Duration;
import java.util.List;

public class ListarTempoMedioServicosOrdemServicoUseCase {

    private final OrdemServicoRepository repository;

    public ListarTempoMedioServicosOrdemServicoUseCase(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    public List<ServicoTempoMedioResponse> executar() {
        return repository.buscarTempoMedioPorServico()
                .stream()
                .map(t -> new ServicoTempoMedioResponse(
                        t.servicoId(),
                        t.nomeServico(),
                        Duration.ofSeconds(t.tempoMedioSegundos().longValue())
                ))
                .toList();
    }
}
