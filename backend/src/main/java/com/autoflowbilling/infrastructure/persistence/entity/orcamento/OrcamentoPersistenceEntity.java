package com.autoflowbilling.infrastructure.persistence.entity.orcamento;

import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orcamento")
@Getter
@Setter
@ToString
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class OrcamentoPersistenceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(name = "ordem_servico_id", nullable = false)
    private Long ordemServicoId;

    /** Identidade pública da OS na integração F4; a chave numérica acima é propriedade local do Billing. */
    @Column(name = "os_id")
    private UUID osId;

    @Column(name = "id_orcamento")
    private UUID idOrcamento;

    @Column(name = "filial_id")
    private UUID filialId;

    @Column(name = "referencia_origem_tipo")
    private String referenciaOrigemTipo;

    @Column(name = "referencia_origem_id")
    private UUID referenciaOrigemId;

    @Column(name = "referencia_origem_revisao")
    private Integer referenciaOrigemRevisao;

    @Column(name = "moeda", length = 3)
    private String moeda;

    @Column(name = "numero_os", nullable = false)
    private String numeroOs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOrcamento tipo;

    @Column(nullable = false)
    private Integer versao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOrcamento status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "disponibilizado_em")
    private LocalDateTime disponibilizadoEm;

    @Column(name = "total_servicos", nullable = false)
    private BigDecimal totalServicos;

    @Column(name = "total_itens", nullable = false)
    private BigDecimal totalItens;

    @Column(name = "total_geral", nullable = false)
    private BigDecimal totalGeral;

    @Column(name = "public_token_hash", nullable = true)
    private String publicTokenHash;

    private LocalDateTime publicTokenExpiraEm;

    @Column(name = "aprovado_em")
    private LocalDateTime aprovadoEm;

    @Column(name = "reprovado_em")
    private LocalDateTime reprovadoEm;

    @Column(name = "assinatura_nome")
    private String assinaturaNome;

    @Column(name = "recusa_motivo")
    private String recusaMotivo;

    @ElementCollection
    @CollectionTable(name = "orcamento_servico_item", joinColumns = @JoinColumn(name = "orcamento_id"))
    @OrderColumn(name = "ordem")
    private List<OrcamentoServicoPersistenceEntity> servicos;

    @ElementCollection
    @CollectionTable(name = "orcamento_item_necessario_item", joinColumns = @JoinColumn(name = "orcamento_id"))
    @OrderColumn(name = "ordem")
    private List<OrcamentoItemNecessarioPersistenceEntity> itens;

    @Embedded
    @NonNull
    private ClienteOrcamentoSnapshotPersistenceEntity cliente;

    @Embedded
    @NonNull
    private VeiculoOrcamentoSnapshotPersistenceEntity veiculo;
}
