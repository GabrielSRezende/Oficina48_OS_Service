package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.infrastructure.entity.PecaEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PecaMapperTest {

    private final PecaMapper mapper = new PecaMapper();

    @Test
    void deveMapearParaEntity() {
        Peca peca = new Peca();
        peca.setId(1L);
        peca.setNome("Filtro");
        peca.setCodigoFabricante("ABC");
        peca.setPreco(BigDecimal.TEN);
        peca.setQuantidadeEstoque(5);

        PecaEntity entity = mapper.toEntity(peca);

        assertEquals(1L, entity.getId());
        assertEquals("Filtro", entity.getNome());
        assertEquals("ABC", entity.getCodigoFabricante());
        assertEquals(BigDecimal.TEN, entity.getPreco());
        assertEquals(5, entity.getQuantidadeEstoque());
    }

    @Test
    void deveMapearParaModel() {
        PecaEntity entity = new PecaEntity();
        entity.setId(2L);
        entity.setNome("Correia");
        entity.setQuantidadeEstoque(5);

        Peca peca = mapper.toModel(entity);

        assertEquals(2L, peca.getId());
        assertEquals("Correia", peca.getNome());
        assertEquals(5, peca.getQuantidadeEstoque());
    }
}
