package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.infrastructure.entity.ClienteEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ClienteMapperTest {

    private final ClienteMapper mapper = new ClienteMapper();

    @Test
    void deveMapearModelParaEntity() {
        Usuario usuario = new Usuario();
        usuario.setId(10L);

        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("João");
        cliente.setDocumento("34413866045");
        cliente.setTelefone("9999");
        cliente.setDataCadastro(LocalDateTime.now());
        cliente.setUsuario(usuario);

        ClienteEntity entity = mapper.toEntity(cliente);

        assertEquals(cliente.getId(), entity.getId());
        assertEquals(cliente.getNome(), entity.getNome());
        assertEquals(cliente.getDocumento(), entity.getDocumento());
        assertEquals(cliente.getTelefone(), entity.getTelefone());
        assertEquals(cliente.getUsuario().getId(), entity.getUsuario().getId());
    }

    @Test
    void deveMapearEntityParaModel() {
        ClienteEntity entity = new ClienteEntity();
        entity.setId(2L);
        entity.setNome("Maria");
        entity.setDocumento("34413866045");

        Cliente cliente = mapper.toModel(entity);

        assertEquals(2L, cliente.getId());
        assertEquals("Maria", cliente.getNome());
    }

    @Test
    void deveRetornarNullQuandoEntradaForNull() {
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toModel(null));
    }
}
