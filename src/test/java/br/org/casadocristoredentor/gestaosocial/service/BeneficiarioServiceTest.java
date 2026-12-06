package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioForm;
import br.org.casadocristoredentor.gestaosocial.dto.ProjetoForm;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BeneficiarioServiceTest {

    @Autowired
    BeneficiarioService service;
    @Autowired
    ProjetoSocialService projetoService;

    ProjetoSocial projeto;

    @BeforeEach
    void setUp() {
        ProjetoForm p = new ProjetoForm();
        p.setNome("Projeto Teste");
        projeto = projetoService.criar(p);
    }

    private BeneficiarioForm form(String nome, LocalDate nascimento, String telefone) {
        BeneficiarioForm f = new BeneficiarioForm();
        f.setNomeCompleto(nome);
        f.setDataNascimento(nascimento);
        f.setTelefone(telefone);
        f.setProjetoId(projeto.getId());
        return f;
    }

    @Test
    @DisplayName("Cadastro válido é salvo com telefone apenas em dígitos e nome sem espaços extras")
    void cadastroValido() {
        Beneficiario b = service.cadastrar(form("  João   da Silva ", LocalDate.of(2012, 5, 3), "(11) 91234-5678"));

        assertThat(b.getId()).isNotNull();
        assertThat(b.getNomeCompleto()).isEqualTo("João da Silva");
        assertThat(b.getTelefone()).isEqualTo("11912345678");
        assertThat(b.getTelefoneFormatado()).isEqualTo("(11) 91234-5678");
        assertThat(b.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Impede cadastro duplicado (mesmo nome, ignorando acentos/maiúsculas, e mesma data de nascimento)")
    void impedeDuplicado() {
        service.cadastrar(form("Maria José", LocalDate.of(2010, 1, 1), null));

        assertThatThrownBy(() -> service.cadastrar(form("MARIA JOSE", LocalDate.of(2010, 1, 1), null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe um beneficiário")
                .extracting("campo").isEqualTo("nomeCompleto");
    }

    @Test
    @DisplayName("Mesmo nome com data de nascimento diferente é permitido (homônimos)")
    void permiteHomonimo() {
        service.cadastrar(form("Ana Lima", LocalDate.of(2010, 1, 1), null));
        assertThat(service.cadastrar(form("Ana Lima", LocalDate.of(2011, 1, 1), null)).getId()).isNotNull();
    }

    @Test
    @DisplayName("Rejeita data de nascimento futura ou anterior a 1900")
    void rejeitaDataInvalida() {
        assertThatThrownBy(() -> service.cadastrar(form("Pedro Alves", LocalDate.now().plusDays(1), null)))
                .isInstanceOf(RegraNegocioException.class).extracting("campo").isEqualTo("dataNascimento");
        assertThatThrownBy(() -> service.cadastrar(form("Pedro Alves", LocalDate.of(1850, 1, 1), null)))
                .isInstanceOf(RegraNegocioException.class).extracting("campo").isEqualTo("dataNascimento");
    }

    @Test
    @DisplayName("Rejeita telefone com quantidade de dígitos inválida")
    void rejeitaTelefoneInvalido() {
        assertThatThrownBy(() -> service.cadastrar(form("Pedro Alves", LocalDate.of(2010, 1, 1), "1234")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Telefone inválido")
                .extracting("campo").isEqualTo("telefone");
    }

    @Test
    @DisplayName("Rejeita projeto inativo")
    void rejeitaProjetoInativo() {
        projetoService.alternarAtivo(projeto.getId());
        assertThatThrownBy(() -> service.cadastrar(form("Pedro Alves", LocalDate.of(2010, 1, 1), null)))
                .isInstanceOf(RegraNegocioException.class)
                .extracting("campo").isEqualTo("projetoId");
    }

    @Test
    @DisplayName("Atualiza os dados de um beneficiário existente")
    void atualiza() {
        Beneficiario b = service.cadastrar(form("Carlos Souza", LocalDate.of(2009, 2, 2), null));

        BeneficiarioForm alteracao = form("Carlos Souza Neto", LocalDate.of(2009, 2, 2), "11 3333-4444");
        service.atualizar(b.getId(), alteracao);

        Beneficiario atualizado = service.buscar(b.getId());
        assertThat(atualizado.getNomeCompleto()).isEqualTo("Carlos Souza Neto");
        assertThat(atualizado.getTelefone()).isEqualTo("1133334444");
    }

    @Test
    @DisplayName("Atualização não pode gerar duplicidade com outro cadastro")
    void atualizacaoNaoDuplica() {
        service.cadastrar(form("Bia Rocha", LocalDate.of(2010, 3, 3), null));
        Beneficiario outro = service.cadastrar(form("Bianca Rocha", LocalDate.of(2010, 3, 3), null));

        assertThatThrownBy(() -> service.atualizar(outro.getId(), form("Bia Rocha", LocalDate.of(2010, 3, 3), null)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("Pesquisa por parte do nome ignora acentos e maiúsculas")
    void pesquisaPorNome() {
        service.cadastrar(form("Luíza Conceição", LocalDate.of(2010, 4, 4), null));
        service.cadastrar(form("Roberto Dias", LocalDate.of(2010, 4, 4), null));

        Page<Beneficiario> resultado = service.pesquisar("conceicao", null, 0);
        assertThat(resultado.getContent()).extracting(Beneficiario::getNomeCompleto).containsExactly("Luíza Conceição");

        assertThat(service.pesquisar("", null, 0).getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Busca de ID inexistente gera RegistroNaoEncontradoException")
    void buscaInexistente() {
        assertThatThrownBy(() -> service.buscar(999_999L)).isInstanceOf(RegistroNaoEncontradoException.class);
    }
}
