package br.com.oficina48.infrastructure.repository.jpa;

import br.com.oficina48.infrastructure.entity.OrdemServicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrdemServicoJpaRepository extends JpaRepository<OrdemServicoEntity, Long> {

    List<OrdemServicoEntity> findAllByDeletedAtIsNull();

    Optional<OrdemServicoEntity> findByIdAndDeletedAtIsNull(Long id);

    Optional<OrdemServicoEntity> findBySagaIdAndDeletedAtIsNull(String sagaId);

    @Query("""
                select os
                from OrdemServicoEntity os
                where os.status not in (
                    br.com.oficina48.domain.enums.StatusOrdemServico.FINALIZADA,
                    br.com.oficina48.domain.enums.StatusOrdemServico.ENTREGUE,
                    br.com.oficina48.domain.enums.StatusOrdemServico.CANCELADA
                )
                and os.deletedAt is null
                order by
                    case os.status
                        when br.com.oficina48.domain.enums.StatusOrdemServico.AGUARDANDO_APROVACAO then 1
                        when br.com.oficina48.domain.enums.StatusOrdemServico.RECEBIDA then 2
                        else 5
                    end asc,
                    os.dataAbertura asc
            """)
    List<OrdemServicoEntity> buscarTodasAtivasOrdenadas();

    @Query("""
                select os
                from OrdemServicoEntity os
                join os.veiculo v
                join v.cliente c
                join c.usuario u
                where u.id = :usuarioId
                and os.status not in (
                    br.com.oficina48.domain.enums.StatusOrdemServico.FINALIZADA,
                    br.com.oficina48.domain.enums.StatusOrdemServico.ENTREGUE,
                    br.com.oficina48.domain.enums.StatusOrdemServico.CANCELADA
                )
                and os.deletedAt is null
                order by
                    case os.status
                        when br.com.oficina48.domain.enums.StatusOrdemServico.AGUARDANDO_APROVACAO then 1
                        when br.com.oficina48.domain.enums.StatusOrdemServico.RECEBIDA then 2
                        else 5
                    end asc,
                    os.dataAbertura asc
            """)
    List<OrdemServicoEntity> buscarTodasOSCliente(
            @Param("usuarioId") Long usuarioId);

    @Query("""
                select os
                from OrdemServicoEntity os
                join os.veiculo v
                join v.cliente c
                join c.usuario u
                where os.id = :ordemId
                  and u.id = :usuarioId
                  and os.deletedAt is null
            """)
    Optional<OrdemServicoEntity> buscarPorIdEUsuario(
            @Param("ordemId") Long ordemId,
            @Param("usuarioId") Long usuarioId);
}
