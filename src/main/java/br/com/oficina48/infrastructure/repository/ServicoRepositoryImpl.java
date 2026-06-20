package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.ServicoMapper;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.ServicoRepository;
import br.com.oficina48.infrastructure.entity.ServicoEntity;
import br.com.oficina48.infrastructure.repository.jpa.ServicoJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ServicoRepositoryImpl implements ServicoRepository {

    private final ServicoJpaRepository repository;
    private final ServicoMapper mapper;

    public ServicoRepositoryImpl(ServicoJpaRepository repository, ServicoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Servico> findAll() {
        final var entities = this.repository.findAllByDeletedAtIsNull();
        return entities.stream().map(this.mapper::toModel).toList();
    }

    @Override
    public Servico save(Servico servico) {
        final var entity = this.mapper.toEntity(servico);
        final var savedEntity = this.repository.save(entity);
        return this.mapper.toModel(savedEntity);
    }

    @Override
    public Optional<Servico> findById(Long id) {
        final var entity =  this.repository.findByIdAndDeletedAtIsNull(id);
        if (entity.isEmpty()) return Optional.empty();
        return Optional.of(this.mapper.toModel(entity.get()));
    }

    @Override
    public Optional<Servico> buscarPorNome(String nome) {
        return this.repository.findByNomeAndDeletedAtIsNull(nome)
                .map(this.mapper::toModel);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        ServicoEntity entity = repository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now());
    }
}
