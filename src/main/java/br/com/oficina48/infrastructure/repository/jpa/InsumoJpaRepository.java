package br.com.oficina48.infrastructure.repository.jpa;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.oficina48.infrastructure.entity.InsumoEntity;

public interface InsumoJpaRepository extends JpaRepository<InsumoEntity, Long> {
    List<InsumoEntity> findAllByDeletedAtIsNull();
    boolean existsByNomeAndDeletedAtIsNull(String nome);
    Optional<InsumoEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<InsumoEntity> findByNomeAndDeletedAtIsNull(String nome);   
}
