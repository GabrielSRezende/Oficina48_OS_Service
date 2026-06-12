package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.infrastructure.entity.PerfilEntity;
import br.com.oficina48.infrastructure.entity.UsuarioEntity;

import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UsuarioMapper {

    public UsuarioEntity toEntity(Usuario usuario) {
        UsuarioEntity e = new UsuarioEntity();
        e.setId(usuario.getId());
        e.setNome(usuario.getNome());
        e.setEmail(usuario.getEmail());
        e.setSenha(usuario.getSenha());
        e.setAtivo(usuario.isAtivo());
        e.setCriadoEm(usuario.getCriadoEm());
        e.setPerfis(
                usuario.getPerfis().stream()
                        .map(p -> new PerfilEntity(p.getId(), p.getNome()))
                        .collect(Collectors.toSet())
        );

        return e;
    }

    public Usuario toModel(UsuarioEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getNome(),
                entity.getEmail(),
                entity.getSenha(),
                entity.isAtivo(),
                entity.getPerfis().stream()
                        .map(p -> new Perfil(p.getId(), p.getNome()))
                        .collect(Collectors.toSet()),
                entity.getCriadoEm()
        );
    }
}
