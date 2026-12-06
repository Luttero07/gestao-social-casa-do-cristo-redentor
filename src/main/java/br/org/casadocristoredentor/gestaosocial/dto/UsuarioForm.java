package br.org.casadocristoredentor.gestaosocial.dto;

import br.org.casadocristoredentor.gestaosocial.model.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UsuarioForm {

    @NotBlank(message = "Informe o nome do funcionário.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    private String nome;

    @NotBlank(message = "Informe o nome de usuário.")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{3,60}$",
            message = "Use de 3 a 60 caracteres: letras, números, ponto, hífen ou sublinhado.")
    private String username;

    @NotBlank(message = "Informe uma senha.")
    @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres.")
    private String senha;

    @NotNull(message = "Selecione o perfil de acesso.")
    private Perfil perfil = Perfil.FUNCIONARIO;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
}
