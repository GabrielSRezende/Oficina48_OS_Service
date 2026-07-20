package br.com.oficina48.application.mapper;

import br.com.oficina48.application.dto.OrdemServicoResponse;
import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OrdemServicoMapperTest {

    private final OrdemServicoMapper mapper = new OrdemServicoMapper(new VeiculoMapper(new ClienteMapper()));

    @Test
    void deveConverterParaEntity() {
        OrdemServico ordemServico = criarOrdemServico();

        OrdemServicoEntity entity = mapper.toEntity(ordemServico);

        assertEquals(ordemServico.getId(), entity.getId());
        assertEquals(ordemServico.getVeiculo().getId(), entity.getVeiculo().getId());
        assertEquals(ordemServico.getStatus(), entity.getStatus());
        assertEquals(ordemServico.getObservacoes(), entity.getObservacoes());
        assertEquals(ordemServico.getSagaId(), entity.getSagaId());
        assertEquals(ordemServico.getMotivoErro().name(), entity.getMotivoErro());
        assertEquals(ordemServico.getValorOrcamento(), entity.getValorOrcamento());
    }

    @Test
    void deveConverterParaModel() {
        OrdemServicoEntity entity = mapper.toEntity(criarOrdemServico());

        OrdemServico model = mapper.toModel(entity);

        assertEquals(entity.getId(), model.getId());
        assertEquals(entity.getVeiculo().getId(), model.getVeiculo().getId());
        assertEquals(entity.getStatus(), model.getStatus());
        assertEquals(entity.getObservacoes(), model.getObservacoes());
        assertEquals(entity.getSagaId(), model.getSagaId());
        assertEquals(entity.getMotivoErro(), model.getMotivoErro().name());
    }

    @Test
    void deveConverterParaResponse() {
        OrdemServicoResponse response = mapper.toResponse(criarOrdemServico());

        assertEquals(100L, response.id());
        assertEquals(2L, response.veiculoId());
    }

    @Test
    void deveRetornarNuloQuandoOrigemForNula() {
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toModel(null));
    }

    private OrdemServico criarOrdemServico() {
        Cliente cliente = new Cliente(1L);
        Veiculo veiculo = new Veiculo("Ford", "Ka", 2020, "ABC1234", Cor.PRETO, Combustivel.FLEX, 1000, "123", cliente);
        veiculo.setId(2L);

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setId(100L);
        ordemServico.setVeiculo(veiculo);
        ordemServico.setStatus(StatusOrdemServico.EM_EXECUCAO);
        ordemServico.setObservacoes("obs");
        ordemServico.setSagaId("saga-1");
        ordemServico.setMotivoErro("INSUMOS_INSUFICIENTES");
        ordemServico.setDataAbertura(LocalDateTime.now().minusDays(1));
        ordemServico.setDataFechamento(LocalDateTime.now());
        ordemServico.setDataUltimaAlteracao(LocalDateTime.now());
        ordemServico.setValorOrcamento(BigDecimal.TEN);
        return ordemServico;
    }
}
