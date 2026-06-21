package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.infrastructure.entity.ClienteEntity;
import br.com.oficina48.infrastructure.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteEntity toEntity(Cliente cliente) {
        if (cliente == null) {
            return null;
        }

        ClienteEntity entity = new ClienteEntity();
        entity.setId(cliente.getId());
        entity.setNome(cliente.getNome());
        if (cliente.getDocumento() != null) {
            entity.setDocumento(cliente.getDocumento());
        }
        entity.setTelefone(cliente.getTelefone());
        entity.setDataCadastro(cliente.getDataCadastro());

        if (cliente.getUsuario() != null) {
            UsuarioEntity usuarioEntity = new UsuarioEntity();
            usuarioEntity.setId(cliente.getUsuario().getId());
            entity.setUsuario(usuarioEntity);
        }

        return entity;
    }

    public Cliente toModel(ClienteEntity entity) {
        if (entity == null) {
            return null;
        }

        Cliente cliente = new Cliente();
        cliente.setId(entity.getId());
        cliente.setNome(entity.getNome());
        if (entity.getDocumento() != null) {
            cliente.setDocumento(entity.getDocumento());
        }
        cliente.setTelefone(entity.getTelefone());
        cliente.setDataCadastro(entity.getDataCadastro());

        if (entity.getUsuario() != null) {
            Usuario usuario = new Usuario();
            usuario.setId(entity.getUsuario().getId());
            cliente.setUsuario(usuario);
        }

        return cliente;
    }
}
