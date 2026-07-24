package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.PerfilMapper;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.repository.PerfilRepository;
import br.com.oficina48.infrastructure.entity.PerfilEntity;
import br.com.oficina48.infrastructure.repository.jpa.PerfilJpaRepository;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Repository;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PerfilRepositoryImpl implements PerfilRepository {

    private final PerfilJpaRepository repo;
    private final PerfilMapper mapper;

    public PerfilRepositoryImpl(PerfilJpaRepository repo, PerfilMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Perfil salvar(Perfil perfil) {
        PerfilEntity entity = new PerfilEntity(
                perfil.getId(),
                perfil.getNome()
        );

        PerfilEntity salvo = repo.save(entity);

        return mapper.toModel(salvo);
    }

    @Override
    public Optional<Perfil> buscarPorId(Long id) {
        return repo.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toModel);
    }

    @Override
    public List<Perfil> listarTodos() {
        return repo.findAllByDeletedAtIsNull()
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        PerfilEntity entity = repo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
    }
}
