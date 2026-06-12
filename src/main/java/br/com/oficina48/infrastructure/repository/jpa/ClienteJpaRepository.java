package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {
    Optional<ClienteEntity> findByDocumentoAndDeletedAtIsNull(String documento);
    List<ClienteEntity> findAllByDeletedAtIsNull();
    Optional<ClienteEntity> findByIdAndDeletedAtIsNull(Long id);
}
