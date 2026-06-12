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

    @Query("""
                select os
                from OrdemServicoEntity os
                where os.status not in (
                    br.com.oficina48.domain.enums.StatusOrdemServico.FINALIZADA,
                    br.com.oficina48.domain.enums.StatusOrdemServico.ENTREGUE
                )
                and os.deletedAt is null
                order by
                    case os.status
                        when br.com.oficina48.domain.enums.StatusOrdemServico.EM_EXECUCAO then 1
                        when br.com.oficina48.domain.enums.StatusOrdemServico.AGUARDANDO_APROVACAO then 2
                        when br.com.oficina48.domain.enums.StatusOrdemServico.EM_DIAGNOSTICO then 3
                        when br.com.oficina48.domain.enums.StatusOrdemServico.RECEBIDA then 4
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
                    br.com.oficina48.domain.enums.StatusOrdemServico.ENTREGUE
                )
                and os.deletedAt is null
                order by
                    case os.status
                        when br.com.oficina48.domain.enums.StatusOrdemServico.EM_EXECUCAO then 1
                        when br.com.oficina48.domain.enums.StatusOrdemServico.AGUARDANDO_APROVACAO then 2
                        when br.com.oficina48.domain.enums.StatusOrdemServico.EM_DIAGNOSTICO then 3
                        when br.com.oficina48.domain.enums.StatusOrdemServico.RECEBIDA then 4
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

    @Query(value = """
                        select
                            s.id as servico_id,
                            s.nome as servico_nome,
                            avg(extract(epoch from (i.fim_execucao - i.inicio_execucao))) as tempo_medio_segundos
                        from ordem_servico.item_servico i
                        join catalogo_servicos.servico s on s.id = i.servico_id
                        where i.inicio_execucao is not null
                          and i.fim_execucao is not null
                        group by s.id, s.nome
            """, nativeQuery = true)
    List<Object[]> buscarTempoMedioPorServico();
}
