package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrdemServicoMapperTest {

    private final ClienteMapper clienteMapper = new ClienteMapper();
    private final VeiculoMapper veiculoMapper = new VeiculoMapper(clienteMapper);
    private final ServicoMapper servicoMapper = new ServicoMapper();
    private final PecaMapper pecaMapper = new PecaMapper();
    private final InsumoMapper insumoMapper = new InsumoMapper();

    private final OrdemServicoMapper mapper =
            new OrdemServicoMapper(
                    veiculoMapper,
                    servicoMapper,
                    pecaMapper,
                    insumoMapper
            );

    @Test
    void deveMapearOrdemServicoBasica() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(5L);

        OrdemServico ordem = new OrdemServico();
        ordem.setId(1L);
        ordem.setVeiculo(veiculo);

        OrdemServicoEntity entity = mapper.toEntity(ordem);

        assertEquals(1L, entity.getId());
        assertNotNull(entity.getVeiculo());
        assertEquals(5L, entity.getVeiculo().getId());
    }

    @Test
    void deveRetornarNullQuandoEntradaForNull() {
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toModel(null));
    }
}
