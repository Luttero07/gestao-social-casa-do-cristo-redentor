package br.org.casadocristoredentor.gestaosocial.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Entity
@Table(name = "beneficiarios",
        indexes = {
                @Index(name = "idx_benef_nome_norm", columnList = "nome_normalizado"),
                @Index(name = "idx_benef_projeto", columnList = "projeto_id")
        },
        uniqueConstraints = @UniqueConstraint(name = "uk_benef_nome_nascimento",
                columnNames = {"nome_normalizado", "data_nascimento"}))
public class Beneficiario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_completo", nullable = false, length = 150)
    private String nomeCompleto;

    /** Nome sem acentos e em minúsculas: usado na busca e para evitar cadastros duplicados. */
    @Column(name = "nome_normalizado", nullable = false, length = 150)
    private String nomeNormalizado;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    /** Somente dígitos (DDD + número). */
    @Column(length = 11)
    private String telefone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id", nullable = false)
    private ProjetoSocial projeto;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    public Beneficiario() {
    }

    @PrePersist
    void antesDeInserir() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void antesDeAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    public int getIdade() {
        return dataNascimento == null ? 0 : Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public String getTelefoneFormatado() {
        if (telefone == null || telefone.isBlank()) {
            return "—";
        }
        if (telefone.length() == 11) {
            return "(%s) %s-%s".formatted(telefone.substring(0, 2), telefone.substring(2, 7), telefone.substring(7));
        }
        if (telefone.length() == 10) {
            return "(%s) %s-%s".formatted(telefone.substring(0, 2), telefone.substring(2, 6), telefone.substring(6));
        }
        return telefone;
    }

    public Long getId() { return id; }
    public String getNomeCompleto() { return nomeCompleto; }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = TextoNormalizado.limpar(nomeCompleto);
        this.nomeNormalizado = TextoNormalizado.de(nomeCompleto);
    }

    public String getNomeNormalizado() { return nomeNormalizado; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public ProjetoSocial getProjeto() { return projeto; }
    public void setProjeto(ProjetoSocial projeto) { this.projeto = projeto; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
