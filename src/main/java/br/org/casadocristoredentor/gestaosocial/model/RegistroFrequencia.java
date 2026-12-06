package br.org.casadocristoredentor.gestaosocial.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_frequencia",
        indexes = {
                @Index(name = "idx_freq_data", columnList = "data_registro"),
                @Index(name = "idx_freq_projeto_data", columnList = "projeto_id, data_registro")
        },
        uniqueConstraints = @UniqueConstraint(name = "uk_freq_benef_projeto_data",
                columnNames = {"beneficiario_id", "projeto_id", "data_registro"}))
public class RegistroFrequencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beneficiario_id", nullable = false)
    private Beneficiario beneficiario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id", nullable = false)
    private ProjetoSocial projeto;

    @Column(name = "data_registro", nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusPresenca status;

    @Column(length = 500)
    private String observacao;

    /** Usuário que realizou o registro (rastreabilidade – LGPD). */
    @Column(name = "registrado_por", nullable = false, length = 60)
    private String registradoPor;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    protected RegistroFrequencia() {
    }

    public RegistroFrequencia(Beneficiario beneficiario, ProjetoSocial projeto, LocalDate data,
                              StatusPresenca status, String observacao, String registradoPor) {
        this.beneficiario = beneficiario;
        this.projeto = projeto;
        this.data = data;
        this.status = status;
        this.observacao = observacao;
        this.registradoPor = registradoPor;
    }

    @PrePersist
    void antesDeInserir() {
        criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Beneficiario getBeneficiario() { return beneficiario; }
    public ProjetoSocial getProjeto() { return projeto; }
    public LocalDate getData() { return data; }
    public StatusPresenca getStatus() { return status; }
    public String getObservacao() { return observacao; }
    public String getRegistradoPor() { return registradoPor; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
