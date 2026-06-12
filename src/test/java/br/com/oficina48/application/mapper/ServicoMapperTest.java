package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.infrastructure.entity.ServicoEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ServicoMapperTest {

    private final ServicoMapper mapper = new ServicoMapper();

    @Test
    void deveMapearParaEntity() {
        Servico servico = new Servico(
                1L,
                "Alinhamento",
                "Desc",
                BigDecimal.valueOf(100)
        );

        ServicoEntity entity = mapper.toEntity(servico);

        assertEquals(1L, entity.getId());
        assertEquals("Alinhamento", entity.getNome());
        assertEquals(BigDecimal.valueOf(100), entity.getPrecoBase());
    }

    @Test
    void deveMapearParaModel() {
        ServicoEntity entity = new ServicoEntity(
                2L,
                "Troca óleo",
                "Desc",
                BigDecimal.valueOf(80)
        );

        Servico servico = mapper.toModel(entity);

        assertEquals(2L, servico.getId());
        assertEquals("Troca óleo", servico.getNome());
    }
}
