package br.org.casadocristoredentor.gestaosocial.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Configurações da aplicação (prefixo {@code app.*}) reunidas em um único objeto tipado.
 * <p>
 * Os valores padrão ficam definidos apenas aqui, e valores inválidos impedem a aplicação
 * de iniciar, em vez de causar erros durante o uso.
 */
@Validated
@ConfigurationProperties(prefix = "app")
public record GestaoSocialProperties(
        @Valid @DefaultValue RegrasBeneficiario beneficiario,
        @Valid @DefaultValue Listagem listagem,
        @Valid @DefaultValue AdminInicial admin) {

    /** Regras do cadastro que ainda dependem de definição da instituição. */
    public record RegrasBeneficiario(@DefaultValue("false") boolean telefoneObrigatorio) {
    }

    /** Paginação das listagens. Limitada para evitar consultas muito grandes. */
    public record Listagem(
            @DefaultValue("20")
            @Min(value = 5, message = "app.listagem.tamanho-pagina deve ser no mínimo 5")
            @Max(value = 100, message = "app.listagem.tamanho-pagina deve ser no máximo 100")
            int tamanhoPagina) {
    }

    /** Dados do primeiro administrador, criado somente quando não existe nenhum usuário. */
    public record AdminInicial(
            @DefaultValue("admin") @NotBlank String username,
            @DefaultValue("Administrador") @NotBlank String nome,
            // Vazia = senha aleatória gerada na inicialização. Se informada, exige o mesmo mínimo dos usuários.
            @DefaultValue("")
            @Pattern(regexp = "^$|^.{8,72}$", message = "app.admin.password deve ter entre 8 e 72 caracteres")
            String password) {

        public boolean senhaInformada() {
            return password != null && !password.isBlank();
        }
    }
}
