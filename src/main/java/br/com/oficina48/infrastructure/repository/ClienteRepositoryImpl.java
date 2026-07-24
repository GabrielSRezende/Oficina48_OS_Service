package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.ClienteMapper;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.infrastructure.entity.ClienteEntity;
import br.com.oficina48.infrastructure.repository.jpa.ClienteJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ClienteRepositoryImpl implements ClienteRepository {

    private final ClienteJpaRepository repo;
    private final ClienteMapper mapper;

    public ClienteRepositoryImpl(ClienteJpaRepository repo, ClienteMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Cliente salvar(Cliente cliente) {
        ClienteEntity entity = mapper.toEntity(cliente);
        entity = repo.save(entity);
        return mapper.toModel(entity);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return repo.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toModel);
    }

    @Override
    public Optional<Cliente> buscarPorDocumento(String documento) {
        return repo.findByDocumentoAndDeletedAtIsNull(documento)
                .map(mapper::toModel);
    }

    @Override
    public List<Cliente> listarTodos() {
        return repo.findAllByDeletedAtIsNull()
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        ClienteEntity entity = repo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
    }
}
