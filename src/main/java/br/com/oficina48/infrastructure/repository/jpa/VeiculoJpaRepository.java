package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.entity.VeiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VeiculoJpaRepository extends JpaRepository<VeiculoEntity, Long> {
    List<VeiculoEntity> findAllByDeletedAtIsNull();
    Optional<VeiculoEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<VeiculoEntity> findByPlacaAndDeletedAtIsNull(String placa);
    List<VeiculoEntity> findByClienteIdAndDeletedAtIsNull(Long clienteId);
}
