package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.infrastructure.entity.VeiculoEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VeiculoMapperTest {

    private final ClienteMapper clienteMapper = new ClienteMapper();
    private final VeiculoMapper mapper = new VeiculoMapper(clienteMapper);

    @Test
    void deveMapearVeiculoParaEntity() {
        Cliente cliente = new Cliente();
        cliente.setId(7L);
        cliente.setNome("Carlos");
        cliente.setDocumento("64348959099");
        cliente.setTelefone("11988887777");


        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);
        veiculo.setMarca("Ford");
        veiculo.setModelo("Fiesta");
        veiculo.setAno(2018);
        veiculo.setPlaca("ABC1234");
        veiculo.setCliente(cliente);

        VeiculoEntity entity = mapper.toEntity(veiculo);

        assertEquals(veiculo.getId(), entity.getId());
        assertEquals(veiculo.getMarca(), entity.getMarca());
        assertEquals(veiculo.getModelo(), entity.getModelo());
        assertEquals(veiculo.getAno(), entity.getAno());
        assertEquals(veiculo.getPlaca(), entity.getPlaca());
        assertNotNull(entity.getCliente());
        assertEquals(7L, entity.getCliente().getId());
    }

    @Test
    void deveMapearEntityParaVeiculo() {
        var clienteEntity = new br.com.oficina48.infrastructure.entity.ClienteEntity();
        clienteEntity.setId(7L);
        clienteEntity.setDocumento("64348959099");

        VeiculoEntity entity = new VeiculoEntity();
        entity.setId(2L);
        entity.setMarca("Chevrolet");
        entity.setModelo("Onix");
        entity.setCliente(clienteEntity);

        Veiculo veiculo = mapper.toModel(entity);

        assertEquals(entity.getId(), veiculo.getId());
        assertEquals(entity.getMarca(), veiculo.getMarca());
        assertEquals(entity.getModelo(), veiculo.getModelo());
        assertNotNull(veiculo.getCliente());
        assertEquals(7L, veiculo.getCliente().getId());
    }

    @Test
    void deveRetornarNullQuandoEntradaForNull() {
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toModel(null));
    }
}
