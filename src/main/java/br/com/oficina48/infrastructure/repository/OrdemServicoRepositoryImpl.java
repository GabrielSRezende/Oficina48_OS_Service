package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.OrdemServicoMapper;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import br.com.oficina48.infrastructure.repository.jpa.OrdemServicoJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrdemServicoRepositoryImpl implements OrdemServicoRepository {

    private final OrdemServicoJpaRepository repo;
    private final OrdemServicoMapper mapper;

    public OrdemServicoRepositoryImpl(OrdemServicoJpaRepository repo, OrdemServicoMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public OrdemServico salvar(OrdemServico ordemServico) {
        OrdemServicoEntity entity = mapper.toEntity(ordemServico);
        entity = repo.save(entity);
        return mapper.toModel(entity);
    }

    @Override
    public List<OrdemServico> listarTodas() {
        return repo.findAllByDeletedAtIsNull()
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    public List<OrdemServico> listarAtivasOrdenadas() {
        return repo.buscarTodasAtivasOrdenadas()
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    public Optional<OrdemServico> buscarPorId(Long id) {
        return repo.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toModel);
    }

    @Override
    public Optional<OrdemServico> buscarPorSagaId(String sagaId) {
        return repo.findBySagaIdAndDeletedAtIsNull(sagaId)
                .map(mapper::toModel);
    }

    @Override
    public List<OrdemServico> buscarTodasOSCliente(Long usuarioId) {
        return repo.buscarTodasOSCliente(usuarioId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    public Optional<OrdemServico> buscarPorIdEUsuario(Long ordemServicoId, Long usuarioId) {
        return repo.buscarPorIdEUsuario(ordemServicoId, usuarioId)
                .map(mapper::toModel);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        OrdemServicoEntity entity = repo.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();
        entity.setDeletedAt(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
    }
}
