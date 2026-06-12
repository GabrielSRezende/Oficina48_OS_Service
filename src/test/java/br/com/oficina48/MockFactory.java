package br.com.oficina48;

import br.com.oficina48.application.dto.AdicionarItensRequest;
import br.com.oficina48.application.dto.ItemQuantidadeRequest;
import br.com.oficina48.application.dto.OrdemServicoRequest;
import br.com.oficina48.application.dto.ServicoRequest;
import br.com.oficina48.domain.enums.TipoItemOrdemServico;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.model.Veiculo;

import java.math.BigDecimal;
import java.util.List;

public class MockFactory {

    private static final MockServicoFactory mockServicoFactory = new MockServicoFactory();
    private static final MockOrdemServicoFactory mockOrdemServicoFactory = new MockOrdemServicoFactory();
    private static final MockVeiculoFactory mockVeiculoFactory = new MockVeiculoFactory();
    private static final MockClienteFactory mockClienteFactory = new MockClienteFactory();
    private static final MockPecaFactory mockPecaFactory = new MockPecaFactory();
    private static final MockInsumoFactory mockInsumoFactory = new MockInsumoFactory();

    public static ServicoRequest mockRequest(String nome, String descricao, BigDecimal precoBase) {
        return mockServicoFactory.mockServicoRequest(nome, descricao, precoBase);
    }

    public static List<Servico> mockServicos() {
        return mockServicoFactory.mockServicos();
    }

    public static Servico mockServico(Long id, String nome, String descricao, BigDecimal precoBase) {
        return mockServicoFactory.mockServico(id, nome, descricao, precoBase);
    }

    public static Servico mockServico(Long id, ServicoRequest request) {
        return mockServicoFactory.mockServico(id, request);
    }

    public static OrdemServicoRequest mockOrdemServicoRequest(Veiculo veiculo, List<OrdemServicoRequest.ItemRequest> servicos, List<OrdemServicoRequest.ItemRequest> pecas, List<OrdemServicoRequest.ItemRequest> insumos) {
        return mockOrdemServicoFactory.mockOrdemServicoRequest(veiculo, servicos, pecas, insumos);
    }

    public static OrdemServicoRequest.ItemRequest mockItemRequest(Long id, BigDecimal quantidade) {
        return mockOrdemServicoFactory.mockItemRequest(id, quantidade);
    }

    public static Veiculo mockVeiculo(Cliente cliente) {
        return mockVeiculoFactory.mockVeiculo(cliente);
    }

    public static Cliente mockCliente() {
        return mockClienteFactory.mockCliente();
    }

    public static Peca mockPeca() {
        return mockPecaFactory.mockPeca();
    }

    public static Insumo mockInsumo() {
        return mockInsumoFactory.mockInsumo();
    }

    public static OrdemServico mockOrdemServico(Veiculo veiculo) {
        return mockOrdemServicoFactory.mockOrdemServico(veiculo);
    }

    public static AdicionarItensRequest mockAdicionarItensRequest(TipoItemOrdemServico tipo, List<ItemQuantidadeRequest> itens) {
        return mockOrdemServicoFactory.mockAdicionarItensRequest(tipo, itens);
    }

    public static ItemQuantidadeRequest mockItemQuantidadeRequest(Long id, double quantidade) {
        return mockOrdemServicoFactory.mockItemQuantidadeRequest(id, quantidade);
    }

}
