package br.com.oficina48.infrastructure.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ServicoEntityTest {

    @Test
    void deveCriarComConstrutor() {
        ServicoEntity entity = new ServicoEntity(
                "Alinhamento",
                "Alinhamento de rodas",
                BigDecimal.valueOf(120)
        );

        assertEquals("Alinhamento", entity.getNome());
        assertEquals("Alinhamento de rodas", entity.getDescricao());
        assertEquals(BigDecimal.valueOf(120), entity.getPrecoBase());
    }

    @Test
    void deveSetarERecuperarCampos() {
        ServicoEntity entity = new ServicoEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setNome("Balanceamento");
        entity.setDescricao("Balanceamento completo");
        entity.setPrecoBase(BigDecimal.valueOf(90));
        entity.setDeletedAt(agora);

        assertEquals("Balanceamento", entity.getNome());
        assertEquals("Balanceamento completo", entity.getDescricao());
        assertEquals(BigDecimal.valueOf(90), entity.getPrecoBase());
        assertEquals(agora, entity.getDeletedAt());
    }
}
