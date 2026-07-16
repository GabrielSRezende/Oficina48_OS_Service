package br.com.oficina48.infrastructure.entity;

import br.com.oficina48.domain.enums.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ordem_servico", schema = "ordem_servico")
@Getter
@Setter
public class OrdemServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veiculo_id")
    private VeiculoEntity veiculo;

    @Enumerated(EnumType.STRING)
    private StatusOrdemServico status;

    private String observacoes;

    @Column(name = "saga_id")
    private String sagaId;

    @Column(name = "data_abertura", nullable = false)
    private LocalDateTime dataAbertura;

    @Column(name = "data_fechamento")
    private LocalDateTime dataFechamento;

    @Column(name = "data_ultima_alteracao")
    private LocalDateTime dataUltimaAlteracao;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "motivo_erro")
    private String motivoErro;

    @Column(name = "valor_orcamento")
    private BigDecimal valorOrcamento;

    public void setMotivoErro(MotivoErro motivoErro) {
        if (motivoErro == null) return;
        this.motivoErro = motivoErro.name();
    }

}
