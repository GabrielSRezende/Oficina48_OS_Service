package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.entity.PerfilEntity;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilJpaRepository extends JpaRepository<PerfilEntity, Long> {   
    Optional<PerfilEntity> findAllByDeletedAtIsNull(); 
    Optional<PerfilEntity> findByIdAndDeletedAtIsNull(Long id);
}

