package br.com.oficina48.application.usecase.ordemservico;

import br.com.oficina48.application.dto.EditarOrdemServicoInput;
import br.com.oficina48.application.usecase.insumo.BuscarInsumoPorIdUseCase;
import br.com.oficina48.application.usecase.peca.BuscarPecaPorIdUseCase;
import br.com.oficina48.application.usecase.servico.BuscarServicoPorIdUseCase;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.model.*;
import br.com.oficina48.domain.repository.OrdemServicoRepository;

import java.util.List;

public class EditarOrdemServicoUseCase {

    private final BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;
    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;
    private final BuscarPecaPorIdUseCase buscarPecaPorIdUseCase;
    private final BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase;

    private final OrdemServicoRepository repository;

    public EditarOrdemServicoUseCase(BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase, BuscarPecaPorIdUseCase buscarPecaPorIdUseCase, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase, OrdemServicoRepository repository) {
        this.buscarOrdemServicoPorIdUseCase = buscarOrdemServicoPorIdUseCase;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
        this.buscarPecaPorIdUseCase = buscarPecaPorIdUseCase;
        this.buscarInsumoPorIdUseCase = buscarInsumoPorIdUseCase;
        this.repository = repository;
    }

    public OrdemServico executar(Long id, EditarOrdemServicoInput input) {
        OrdemServico ordem = buscarOrdemServicoPorIdUseCase.executar(id);

        Veiculo veiculo = null;
        if (input.veiculoId() != null) {
            veiculo = buscarVeiculoPorIdUseCase.executar(input.veiculoId());
        }

        List<ItemServico> servicos = mapServicos(input.servicos());
        List<ItemPeca> pecas = mapPecas(input.pecas());
        List<ItemInsumo> insumos = mapInsumos(input.insumos());

        ordem.editarCompleta(
                veiculo,
                input.observacoes(),
                servicos,
                pecas,
                insumos
        );

        return repository.salvar(ordem);
    }

    private List<ItemServico> mapServicos(
            List<EditarOrdemServicoInput.ItemInput> itens
    ) {
        if (itens == null) return List.of();

        return itens.stream().map(i -> {
            Servico servico = buscarServicoPorIdUseCase.executar(i.id());

            return new ItemServico(
                    servico,
                    i.quantidade().intValue(),
                    servico.getPrecoBase()
            );
        }).toList();
    }

    private List<ItemPeca> mapPecas(
            List<EditarOrdemServicoInput.ItemInput> itens
    ) {
        if (itens == null) return List.of();

        return itens.stream().map(i -> {
            Peca peca = buscarPecaPorIdUseCase.executar(i.id());

            return new ItemPeca(
                    peca,
                    i.quantidade().intValue(),
                    peca.getPreco()
            );
        }).toList();
    }

    private List<ItemInsumo> mapInsumos(
            List<EditarOrdemServicoInput.ItemInput> itens
    ) {
        if (itens == null) return List.of();

        return itens.stream().map(i -> {
            Insumo insumo = buscarInsumoPorIdUseCase.executar(i.id());

            return new ItemInsumo(
                    insumo,
                    i.quantidade(),
                    insumo.getPrecoUnitario()
            );
        }).toList();
    }
}
