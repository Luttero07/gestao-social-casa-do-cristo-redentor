package br.org.casadocristoredentor.gestaosocial.dto;

import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Dados do formulário de cadastro/edição de beneficiário. */
public class BeneficiarioForm {

    private Long id;

    @NotBlank(message = "Informe o nome completo.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    // Campo vazio é tratado somente por @NotBlank, evitando mensagens repetidas.
    @Pattern(regexp = "^\\s*$|^\\s*[\\p{L}][\\p{L} .'-]{2,}$",
            message = "O nome deve ter ao menos 3 caracteres e conter apenas letras, espaços, apóstrofo ou hífen.")
    private String nomeCompleto;

    @NotNull(message = "Informe a data de nascimento.")
    @Past(message = "A data de nascimento deve ser anterior à data de hoje.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataNascimento;

    @Size(max = 20, message = "Telefone muito longo.")
    private String telefone;

    @NotNull(message = "Selecione o projeto social.")
    private Long projetoId;

    public static BeneficiarioForm de(Beneficiario b) {
        BeneficiarioForm form = new BeneficiarioForm();
        form.id = b.getId();
        form.nomeCompleto = b.getNomeCompleto();
        form.dataNascimento = b.getDataNascimento();
        form.telefone = b.getTelefone();
        form.projetoId = b.getProjeto().getId();
        return form;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public Long getProjetoId() { return projetoId; }
    public void setProjetoId(Long projetoId) { this.projetoId = projetoId; }
}
