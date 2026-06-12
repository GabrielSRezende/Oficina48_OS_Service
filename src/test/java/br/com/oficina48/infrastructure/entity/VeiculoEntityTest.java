package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class VeiculoEntityTest {

    @Test
    void deveSetarERecuperarCampos() {
        VeiculoEntity entity = new VeiculoEntity();
        ClienteEntity cliente = new ClienteEntity();
        LocalDateTime agora = LocalDateTime.now();

        entity.setId(1L);
        entity.setMarca("Ford");
        entity.setModelo("Fiesta");
        entity.setAno(2018);
        entity.setPlaca("ABC-1234");
        entity.setCor(Cor.PRETO);
        entity.setCombustivel(Combustivel.GASOLINA);
        entity.setQuilometragem(85000);
        entity.setRenavam("123456789");
        entity.setCliente(cliente);
        entity.setDeletedAt(agora);

        assertEquals(1L, entity.getId());
        assertEquals("Ford", entity.getMarca());
        assertEquals("Fiesta", entity.getModelo());
        assertEquals(2018, entity.getAno());
        assertEquals("ABC-1234", entity.getPlaca());
        assertEquals(Cor.PRETO, entity.getCor());
        assertEquals(Combustivel.GASOLINA, entity.getCombustivel());
        assertEquals(85000, entity.getQuilometragem());
        assertEquals("123456789", entity.getRenavam());
        assertEquals(cliente, entity.getCliente());
        assertEquals(agora, entity.getDeletedAt());
    }
}
