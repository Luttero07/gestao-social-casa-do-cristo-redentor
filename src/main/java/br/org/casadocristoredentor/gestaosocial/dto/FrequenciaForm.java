package br.org.casadocristoredentor.gestaosocial.dto;

import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Dados do formulário de registro de frequência. */
public class FrequenciaForm {

    @NotNull(message = "Selecione o beneficiário.")
    private Long beneficiarioId;

    @NotNull(message = "Selecione o projeto social.")
    private Long projetoId;

    @NotNull(message = "Informe a data do registro.")
    @PastOrPresent(message = "A data do registro não pode ser uma data futura.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate data = LocalDate.now();

    @NotNull(message = "Informe se o beneficiário esteve presente ou ausente.")
    private StatusPresenca status;

    @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres.")
    private String observacao;

    public Long getBeneficiarioId() { return beneficiarioId; }
    public void setBeneficiarioId(Long beneficiarioId) { this.beneficiarioId = beneficiarioId; }
    public Long getProjetoId() { return projetoId; }
    public void setProjetoId(Long projetoId) { this.projetoId = projetoId; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public StatusPresenca getStatus() { return status; }
    public void setStatus(StatusPresenca status) { this.status = status; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
