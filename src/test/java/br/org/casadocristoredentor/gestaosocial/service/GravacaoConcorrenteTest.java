package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.config.GestaoSocialProperties;
import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioForm;
import br.org.casadocristoredentor.gestaosocial.dto.UsuarioForm;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.repository.BeneficiarioRepository;
import br.org.casadocristoredentor.gestaosocial.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Simula dois funcionários gravando o mesmo registro ao mesmo tempo: a verificação prévia
 * ("já existe?") passa para os dois, e o banco rejeita o segundo pela restrição única.
 * O usuário deve receber a mensagem de negócio, e não um erro 500.
 */
class GravacaoConcorrenteTest {

    private final GestaoSocialProperties propriedades = new GestaoSocialProperties(
            new GestaoSocialProperties.RegrasBeneficiario(false),
            new GestaoSocialProperties.Listagem(20),
            new GestaoSocialProperties.AdminInicial("admin", "Administrador", ""));

    @Test
    @DisplayName("Cadastro de beneficiário: violação da restrição única vira mensagem de duplicidade")
    void beneficiarioDuplicadoConcorrente() {
        BeneficiarioRepository repository = mock(BeneficiarioRepository.class);
        ProjetoSocialService projetoService = mock(ProjetoSocialService.class);
        when(repository.existsByNomeNormalizadoAndDataNascimento(anyString(), any())).thenReturn(false);
        when(projetoService.buscarAtivo(eq(1L), anyString())).thenReturn(new ProjetoSocial("Projeto", null));
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk_benef_nome_nascimento"));

        BeneficiarioService service = new BeneficiarioService(repository, projetoService, propriedades);
        BeneficiarioForm form = new BeneficiarioForm();
        form.setNomeCompleto("Ana Lima");
        form.setDataNascimento(LocalDate.of(2010, 1, 1));
        form.setProjetoId(1L);

        assertThatThrownBy(() -> service.cadastrar(form))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe um beneficiário")
                .extracting("campo").isEqualTo("nomeCompleto");
    }

    @Test
    @DisplayName("Criação de usuário: violação da restrição única vira mensagem de nome de usuário em uso")
    void usuarioDuplicadoConcorrente() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        when(repository.existsByUsernameIgnoreCase(anyString())).thenReturn(false);
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk_username"));

        UsuarioService service = new UsuarioService(repository, NoOpPasswordEncoder.getInstance());
        UsuarioForm form = new UsuarioForm();
        form.setNome("Maria");
        form.setUsername("maria");
        form.setSenha("senha-segura");

        assertThatThrownBy(() -> service.criar(form))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("campo").isEqualTo("username");
    }
}
