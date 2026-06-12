package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {
    List<UsuarioEntity> findAllByDeletedAtIsNull();
    Optional<UsuarioEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<UsuarioEntity> findByEmailAndDeletedAtIsNull(String email);
}
