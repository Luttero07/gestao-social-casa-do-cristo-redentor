package br.org.casadocristoredentor.gestaosocial.config;

import br.org.casadocristoredentor.gestaosocial.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cria o primeiro administrador quando o banco não possui nenhum usuário.
 * A senha vem de APP_ADMIN_PASSWORD; se ausente, é gerada aleatoriamente e exibida uma única vez no log.
 */
@Component
@Order(1)
public class AdminInicialInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicialInitializer.class);

    private final UsuarioService usuarioService;
    private final GestaoSocialProperties.AdminInicial admin;

    public AdminInicialInitializer(UsuarioService usuarioService, GestaoSocialProperties propriedades) {
        this.usuarioService = usuarioService;
        this.admin = propriedades.admin();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioService.existeAlgumUsuario()) {
            return;
        }
        boolean senhaGerada = !admin.senhaInformada();
        String senhaFinal = senhaGerada ? gerarSenha() : admin.password();
        String username = admin.username().trim().toLowerCase();
        usuarioService.criarAdministrador(admin.nome(), username, senhaFinal);
        if (senhaGerada) {
            log.warn("""

                    ===============================================================
                     Administrador inicial criado. Usuário: {}  Senha: {}
                     Anote esta senha e cadastre os funcionários em "Usuários".
                    ===============================================================""", username, senhaFinal);
        } else {
            log.info("Administrador inicial '{}' criado com a senha definida em APP_ADMIN_PASSWORD.", username);
        }
    }

    private static String gerarSenha() {
        byte[] bytes = new byte[12];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
