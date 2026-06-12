package br.com.oficina48.infrastructure.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.application.mapper.InsumoMapper;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.infrastructure.entity.InsumoEntity;
import br.com.oficina48.infrastructure.repository.jpa.InsumoJpaRepository;

@Repository
public class InsumoRepositoryImpl implements InsumoRepository {

    private final InsumoJpaRepository jpaRepository;
    private final InsumoMapper mapper;

    public InsumoRepositoryImpl(InsumoJpaRepository jpaRepository, InsumoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Insumo salvar(Insumo insumo) {
        InsumoEntity entity = mapper.toEntity(insumo);
        InsumoEntity insumoSalvo = jpaRepository.save(entity);
        return mapper.toModel(insumoSalvo);
    }

    @Override
    public Optional<Insumo> buscarPorId(Long id) {
        return jpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toModel);
    }

    @Override
    public Optional<Insumo> buscarPorNome(String nome) {
        return jpaRepository.findByNomeAndDeletedAtIsNull(nome)
                .map(mapper::toModel);
    }

    @Override
    public List<Insumo> listarTodos() {
        return jpaRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(mapper::toModel)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        InsumoEntity entity = jpaRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now());
    }

    @Override
    public Boolean existe(Insumo insumo) {
        return jpaRepository.findByNomeAndDeletedAtIsNull(insumo.getNome()).isPresent();
    }

}
