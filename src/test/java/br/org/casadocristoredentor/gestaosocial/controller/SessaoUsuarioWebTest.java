package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SessaoUsuarioWebTest {

    @Autowired
    MockMvc mvc;

    @MockitoSpyBean
    UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("Após o login, o nome do usuário vem da sessão: navegar não consulta a tabela de usuários")
    void nomeDoUsuarioVemDaSessao() throws Exception {
        MockHttpSession sessao = (MockHttpSession) mvc.perform(formLogin("/login").user("admin").password("senha-de-teste"))
                .andReturn().getRequest().getSession();
        clearInvocations(usuarioRepository);

        for (String url : new String[]{"/", "/beneficiarios", "/relatorios"}) {
            mvc.perform(get(url).session(sessao))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Administrador")));
        }
        verify(usuarioRepository, never()).findByUsername(anyString());
    }
}
