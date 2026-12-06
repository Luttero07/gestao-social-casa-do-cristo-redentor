package br.org.casadocristoredentor.gestaosocial.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class GestaoSocialPropertiesTest {

    @Configuration
    @EnableConfigurationProperties(GestaoSocialProperties.class)
    static class Config {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class);

    @Test
    @DisplayName("Sem configuração, usa os valores padrão definidos em um único lugar")
    void valoresPadrao() {
        runner.run(ctx -> {
            GestaoSocialProperties p = ctx.getBean(GestaoSocialProperties.class);
            assertThat(p.listagem().tamanhoPagina()).isEqualTo(20);
            assertThat(p.beneficiario().telefoneObrigatorio()).isFalse();
            assertThat(p.admin().username()).isEqualTo("admin");
            assertThat(p.admin().senhaInformada()).isFalse();
        });
    }

    @Test
    @DisplayName("Tamanho de página fora do intervalo impede a aplicação de iniciar")
    void tamanhoPaginaInvalido() {
        runner.withPropertyValues("app.listagem.tamanho-pagina=5000")
                .run(ctx -> assertThat(ctx).hasFailed());
    }

    @Test
    @DisplayName("Senha inicial do administrador curta demais impede a aplicação de iniciar")
    void senhaAdminCurta() {
        runner.withPropertyValues("app.admin.password=123")
                .run(ctx -> assertThat(ctx).hasFailed());
    }
}
