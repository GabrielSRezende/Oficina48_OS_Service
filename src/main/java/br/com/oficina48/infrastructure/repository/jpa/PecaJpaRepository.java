package br.com.oficina48.infrastructure.repository.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.oficina48.infrastructure.entity.PecaEntity;

public interface PecaJpaRepository extends JpaRepository<PecaEntity, Long> {
    List<PecaEntity> findAllByDeletedAtIsNull();
    boolean existsByNomeAndDeletedAtIsNull(String nome);
    Optional<PecaEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<PecaEntity> findByNomeAndDeletedAtIsNull(String nome);
    List<PecaEntity> findByCodigoFabricanteAndDeletedAtIsNull(String codigo);    
}
