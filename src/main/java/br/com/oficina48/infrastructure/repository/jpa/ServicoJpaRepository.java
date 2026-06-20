package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.entity.ServicoEntity;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoJpaRepository extends JpaRepository<ServicoEntity, Long> {
    List<ServicoEntity> findAllByDeletedAtIsNull();
    Optional<ServicoEntity> findByIdAndDeletedAtIsNull(Long id);
    Optional<ServicoEntity> findByNomeAndDeletedAtIsNull(String nome);
}
