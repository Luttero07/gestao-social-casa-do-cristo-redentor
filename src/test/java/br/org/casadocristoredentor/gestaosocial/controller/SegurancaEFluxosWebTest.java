package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.dto.ProjetoForm;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.repository.BeneficiarioRepository;
import br.org.casadocristoredentor.gestaosocial.service.ProjetoSocialService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SegurancaEFluxosWebTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ProjetoSocialService projetoService;
    @Autowired
    BeneficiarioRepository beneficiarioRepository;

    ProjetoSocial projeto;

    @BeforeEach
    void setUp() {
        ProjetoForm p = new ProjetoForm();
        p.setNome("Projeto Web");
        projeto = projetoService.criar(p);
    }

    @Test
    @DisplayName("Monitoramento: /actuator/health é público, informa UP e não expõe outros endpoints")
    void healthCheckPublicoSemDetalhes() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
        mvc.perform(get("/actuator/env")).andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("Usuário não autenticado é redirecionado para o login")
    void naoAutenticadoRedirecionaParaLogin() throws Exception {
        for (String url : new String[]{"/", "/beneficiarios", "/beneficiarios/novo", "/frequencia/novo",
                "/frequencia/historico", "/relatorios"}) {
            mvc.perform(get(url)).andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    @DisplayName("Página de login é pública e o administrador inicial consegue autenticar")
    void login() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("Entrar no sistema")));
        mvc.perform(formLogin("/login").user("admin").password("senha-de-teste"))
                .andExpect(authenticated().withUsername("admin"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(formLogin("/login").user("admin").password("errada"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?erro"));
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Dashboard exibe as ações principais e o usuário autenticado")
    void dashboard() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Cadastrar beneficiário")))
                .andExpect(content().string(containsString("Registrar frequência")))
                .andExpect(content().string(containsString("Ver relatórios")))
                .andExpect(content().string(containsString("Usuário autenticado")));
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Cadastro com campos obrigatórios vazios exibe mensagens de erro e não salva")
    void cadastroVazio() throws Exception {
        mvc.perform(post("/beneficiarios").with(csrf())
                        .param("nomeCompleto", "").param("dataNascimento", "").param("projetoId", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("beneficiarios/form"))
                .andExpect(model().attributeHasFieldErrors("form", "nomeCompleto", "dataNascimento", "projetoId"))
                .andExpect(model().attributeErrorCount("form", 3)) // uma mensagem por campo, sem repetições
                .andExpect(content().string(containsString("Não foi possível salvar o cadastro")))
                .andExpect(content().string(containsString("Informe o nome completo.")));
        assertThat(beneficiarioRepository.count()).isZero();
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Cadastro com telefone inválido exibe erro no campo")
    void cadastroTelefoneInvalido() throws Exception {
        mvc.perform(post("/beneficiarios").with(csrf())
                        .param("nomeCompleto", "Teste Silva").param("dataNascimento", "2010-01-01")
                        .param("telefone", "999").param("projetoId", projeto.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "telefone"));
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Cadastro válido redireciona para a ficha com mensagem de confirmação")
    void cadastroValido() throws Exception {
        mvc.perform(post("/beneficiarios").with(csrf())
                        .param("nomeCompleto", "Teste Silva").param("dataNascimento", "2010-01-01")
                        .param("telefone", "(11) 91234-5678").param("projetoId", projeto.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("sucesso",
                        "Cadastro realizado com sucesso! O beneficiário foi registrado no sistema."));
        assertThat(beneficiarioRepository.count()).isEqualTo(1);

        Long id = beneficiarioRepository.findAll().getFirst().getId();
        mvc.perform(get("/beneficiarios/" + id)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Teste Silva")))
                .andExpect(content().string(containsString("(11) 91234-5678")));
        mvc.perform(get("/beneficiarios").param("nome", "teste")).andExpect(status().isOk())
                .andExpect(content().string(containsString("1 beneficiário encontrado")));
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Envio sem token CSRF é bloqueado")
    void semCsrf() throws Exception {
        mvc.perform(post("/beneficiarios").param("nomeCompleto", "X")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Funcionário não acessa as áreas administrativas")
    void funcionarioSemAcessoAdmin() throws Exception {
        mvc.perform(get("/projetos")).andExpect(status().isForbidden());
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("Administrador acessa projetos e usuários")
    void adminAcessa() throws Exception {
        mvc.perform(get("/projetos")).andExpect(status().isOk());
        mvc.perform(get("/usuarios")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Registro de frequência válido e consulta do histórico")
    void fluxoFrequencia() throws Exception {
        mvc.perform(post("/beneficiarios").with(csrf())
                .param("nomeCompleto", "Freq Teste").param("dataNascimento", "2011-01-01")
                .param("projetoId", projeto.getId().toString()));
        Long id = beneficiarioRepository.findAll().getFirst().getId();

        mvc.perform(get("/frequencia/novo").param("beneficiarioId", id.toString())).andExpect(status().isOk());
        mvc.perform(post("/frequencia").with(csrf())
                        .param("beneficiarioId", id.toString()).param("projetoId", projeto.getId().toString())
                        .param("data", java.time.LocalDate.now().toString()).param("status", "PRESENTE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("sucesso"));

        mvc.perform(get("/frequencia/historico").param("nome", "freq"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("1 registro encontrado")));
        mvc.perform(get("/relatorios")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Projeto Web")));
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Registro de frequência sem situação exibe erro")
    void frequenciaInvalida() throws Exception {
        mvc.perform(post("/frequencia").with(csrf()).param("data", java.time.LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "beneficiarioId", "projetoId", "status"))
                .andExpect(content().string(containsString("Não foi possível registrar a frequência")));
    }

    @Test
    @WithMockUser(username = "func", roles = "FUNCIONARIO")
    @DisplayName("Beneficiário inexistente retorna página 404 amigável")
    void naoEncontrado() throws Exception {
        mvc.perform(get("/beneficiarios/999999")).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Beneficiário não encontrado")));
    }
}
