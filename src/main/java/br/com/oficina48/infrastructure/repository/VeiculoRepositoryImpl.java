package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.application.mapper.VeiculoMapper;
import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.domain.repository.VeiculoRepository;
import br.com.oficina48.infrastructure.entity.VeiculoEntity;
import br.com.oficina48.infrastructure.repository.jpa.VeiculoJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class VeiculoRepositoryImpl implements VeiculoRepository {

    private final VeiculoJpaRepository jpaRepository;
    private final VeiculoMapper mapper;

    public VeiculoRepositoryImpl(VeiculoJpaRepository jpaRepository, VeiculoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Veiculo salvar(Veiculo veiculo) {
        VeiculoEntity entity = mapper.toEntity(veiculo);

        VeiculoEntity veiculoSalvo = jpaRepository.save(entity);

        return mapper.toModel(veiculoSalvo);
    }

    @Override
    public Optional<Veiculo> buscarPorId(Long id) {
        return jpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toModel);
    }

    @Override
    public Optional<Veiculo> buscarPorPlaca(String placa) {
        return jpaRepository.findByPlacaAndDeletedAtIsNull(placa)
            .map(mapper::toModel);
    }

    @Override
    public List<Veiculo> buscarPorClienteId(Long clienteId) {
        return jpaRepository.findByClienteIdAndDeletedAtIsNull(clienteId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    @Override
    public List<Veiculo> listarTodos() {
        return jpaRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(mapper::toModel)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        VeiculoEntity entity = jpaRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow();

        entity.setDeletedAt(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));
    }
}
