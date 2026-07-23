package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.entity.UsuarioEntity;
import br.com.oficina48.infrastructure.repository.jpa.UsuarioJpaRepository;
import br.com.oficina48.application.mapper.UsuarioMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepositoryImpl implements UsuarioRepository {

    private final UsuarioJpaRepository repo;
    private final UsuarioMapper mapper;

    public UsuarioRepositoryImpl(UsuarioJpaRepository repo, UsuarioMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        UsuarioEntity entity = mapper.toEntity(usuario);
        entity = repo.save(entity);
        return mapper.toModel(entity);
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return repo.findByIdAndDeletedAtIsNull(id).map(mapper::toModel);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repo.findByEmailAndDeletedAtIsNull(email).map(mapper::toModel);
    }

    @Override
    public List<Usuario> listarTodos() {
        return repo.findAllByDeletedAtIsNull().stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        UsuarioEntity entity = repo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
    }
}

