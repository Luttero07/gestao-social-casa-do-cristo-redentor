package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.dto.*;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.model.RegistroFrequencia;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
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
class FrequenciaServiceTest {

    @Autowired
    FrequenciaService service;
    @Autowired
    BeneficiarioService beneficiarioService;
    @Autowired
    ProjetoSocialService projetoService;
    @Autowired
    RelatorioService relatorioService;

    ProjetoSocial projeto;
    Beneficiario beneficiario;

    @BeforeEach
    void setUp() {
        ProjetoForm p = new ProjetoForm();
        p.setNome("Oficina Teste");
        projeto = projetoService.criar(p);

        BeneficiarioForm b = new BeneficiarioForm();
        b.setNomeCompleto("Julia Teste");
        b.setDataNascimento(LocalDate.of(2012, 6, 1));
        b.setProjetoId(projeto.getId());
        beneficiario = beneficiarioService.cadastrar(b);
    }

    private FrequenciaForm form(LocalDate data, StatusPresenca status) {
        FrequenciaForm f = new FrequenciaForm();
        f.setBeneficiarioId(beneficiario.getId());
        f.setProjetoId(projeto.getId());
        f.setData(data);
        f.setStatus(status);
        return f;
    }

    @Test
    @DisplayName("Registra frequência e guarda o usuário responsável")
    void registra() {
        RegistroFrequencia r = service.registrar(form(LocalDate.now(), StatusPresenca.PRESENTE), "func1");

        assertThat(r.getId()).isNotNull();
        assertThat(r.getRegistradoPor()).isEqualTo("func1");
        assertThat(service.contarPorStatus(beneficiario.getId(), StatusPresenca.PRESENTE)).isEqualTo(1);
    }

    @Test
    @DisplayName("Impede dois registros do mesmo beneficiário, projeto e data")
    void impedeDuplicidade() {
        service.registrar(form(LocalDate.now(), StatusPresenca.PRESENTE), "func1");
        assertThatThrownBy(() -> service.registrar(form(LocalDate.now(), StatusPresenca.AUSENTE), "func1"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe um registro");
    }

    @Test
    @DisplayName("Rejeita data futura")
    void rejeitaDataFutura() {
        assertThatThrownBy(() -> service.registrar(form(LocalDate.now().plusDays(1), StatusPresenca.PRESENTE), "f"))
                .isInstanceOf(RegraNegocioException.class).extracting("campo").isEqualTo("data");
    }

    @Test
    @DisplayName("Rejeita registro para beneficiário inativo ou inexistente")
    void rejeitaBeneficiarioInvalido() {
        beneficiarioService.alternarAtivo(beneficiario.getId());
        assertThatThrownBy(() -> service.registrar(form(LocalDate.now(), StatusPresenca.PRESENTE), "f"))
                .isInstanceOf(RegraNegocioException.class).hasMessageContaining("inativo");

        FrequenciaForm inexistente = form(LocalDate.now(), StatusPresenca.PRESENTE);
        inexistente.setBeneficiarioId(987_654L);
        assertThatThrownBy(() -> service.registrar(inexistente, "f"))
                .isInstanceOf(RegraNegocioException.class).extracting("campo").isEqualTo("beneficiarioId");
    }

    @Test
    @DisplayName("Consulta o histórico do mais recente para o mais antigo, com filtros")
    void consultaHistorico() {
        LocalDate hoje = LocalDate.now();
        service.registrar(form(hoje.minusDays(2), StatusPresenca.AUSENTE), "f");
        service.registrar(form(hoje, StatusPresenca.PRESENTE), "f");

        Page<RegistroFrequencia> todos = service.historicoDoBeneficiario(beneficiario.getId(), 0);
        assertThat(todos.getContent()).extracting(RegistroFrequencia::getData).containsExactly(hoje, hoje.minusDays(2));

        FiltroHistorico filtro = new FiltroHistorico();
        filtro.setNome("julia");
        filtro.setInicio(hoje.minusDays(1));
        assertThat(service.pesquisarHistorico(filtro, 0).getTotalElements()).isEqualTo(1);

        filtro.setInicio(hoje.plusDays(1));
        filtro.setFim(hoje);
        assertThatThrownBy(() -> service.pesquisarHistorico(filtro, 0)).isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("Relatório consolida totais e dados por projeto")
    void relatorio() {
        LocalDate hoje = LocalDate.now();
        service.registrar(form(hoje, StatusPresenca.PRESENTE), "f");
        service.registrar(form(hoje.minusDays(1), StatusPresenca.AUSENTE), "f");

        RelatorioGeral r = relatorioService.gerar(hoje.minusDays(7), hoje);

        assertThat(r.totalBeneficiarios()).isEqualTo(1);
        assertThat(r.registrosNoPeriodo()).isEqualTo(2);
        assertThat(r.percentualAtivosAtendidos()).isEqualTo(100);
        ResumoProjeto resumo = r.porProjeto().stream()
                .filter(p -> p.projetoId().equals(projeto.getId())).findFirst().orElseThrow();
        assertThat(resumo.presencas()).isEqualTo(1);
        assertThat(resumo.ausencias()).isEqualTo(1);
        assertThat(resumo.taxaPresenca()).isEqualTo(50);
    }
}
