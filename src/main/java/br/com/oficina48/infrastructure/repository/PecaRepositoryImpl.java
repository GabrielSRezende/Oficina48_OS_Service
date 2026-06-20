package br.com.oficina48.infrastructure.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.application.mapper.PecaMapper;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.repository.PecaRepository;
import br.com.oficina48.infrastructure.entity.PecaEntity;
import br.com.oficina48.infrastructure.repository.jpa.PecaJpaRepository;

@Repository
public class PecaRepositoryImpl implements PecaRepository {

    private final PecaJpaRepository jpaRepository;
    private final PecaMapper mapper;

    public PecaRepositoryImpl(PecaJpaRepository jpaRepository, PecaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Peca salvar(Peca peca) {
        PecaEntity entity = mapper.toEntity(peca);
        PecaEntity pecaSalva = jpaRepository.save(entity);
        return mapper.toModel(pecaSalva);
    }

    @Override
    public Optional<Peca> buscarPorId(Long id) {
        return jpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toModel);
    }

    @Override
    public Optional<Peca> buscarPorNome(String nome) {
        return jpaRepository.findByNomeAndDeletedAtIsNull(nome)
                .map(mapper::toModel);
    }

    @Override
    public Optional<Peca> buscarPorCodigoFabricante(String codigoFabricante) {
        return jpaRepository.findByCodigoFabricanteAndDeletedAtIsNull(codigoFabricante)
                .stream()
                .findFirst()
                .map(mapper::toModel);
    }

    @Override
    public List<Peca> listarTodos() {
        return jpaRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(mapper::toModel)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        PecaEntity entity = jpaRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now());
    }

    @Override
    public Boolean existe(Peca peca) {
        return jpaRepository.existsByNomeAndDeletedAtIsNull(peca.getNome());
    }

}
