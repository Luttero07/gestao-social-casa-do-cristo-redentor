package br.org.casadocristoredentor.gestaosocial.config;

import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioForm;
import br.org.casadocristoredentor.gestaosocial.dto.FrequenciaForm;
import br.org.casadocristoredentor.gestaosocial.dto.ProjetoForm;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import br.org.casadocristoredentor.gestaosocial.service.BeneficiarioService;
import br.org.casadocristoredentor.gestaosocial.service.FrequenciaService;
import br.org.casadocristoredentor.gestaosocial.service.ProjetoSocialService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Dados FICTÍCIOS carregados apenas no perfil "demo" (banco em memória).
 * Nunca são gravados no MySQL de produção.
 */
@Component
@Profile("demo")
@Order(2)
public class DadosDemonstracaoLoader implements ApplicationRunner {

    private final ProjetoSocialService projetoService;
    private final BeneficiarioService beneficiarioService;
    private final FrequenciaService frequenciaService;

    public DadosDemonstracaoLoader(ProjetoSocialService projetoService,
                                   BeneficiarioService beneficiarioService,
                                   FrequenciaService frequenciaService) {
        this.projetoService = projetoService;
        this.beneficiarioService = beneficiarioService;
        this.frequenciaService = frequenciaService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!projetoService.listarTodos().isEmpty()) {
            return;
        }
        ProjetoSocial a = projetoService.criar(projeto("Projeto Demonstração A", "Projeto fictício para demonstração"));
        ProjetoSocial b = projetoService.criar(projeto("Projeto Demonstração B", "Projeto fictício para demonstração"));

        List<String> nomes = List.of("Ana Exemplo Silva", "Bruno Teste Souza", "Carla Demo Oliveira",
                "Daniel Fictício Santos", "Elisa Amostra Lima", "Fábio Simulado Costa");
        long[] ids = new long[nomes.size()];
        for (int i = 0; i < nomes.size(); i++) {
            BeneficiarioForm f = new BeneficiarioForm();
            f.setNomeCompleto(nomes.get(i));
            f.setDataNascimento(LocalDate.of(2010 + i, 1 + i, 10 + i));
            f.setTelefone(i % 2 == 0 ? "(11) 90000-000" + i : "");
            f.setProjetoId(i < 4 ? a.getId() : b.getId());
            ids[i] = beneficiarioService.cadastrar(f).getId();
        }
        for (int dia = 1; dia <= 3; dia++) {
            for (int i = 0; i < ids.length; i++) {
                FrequenciaForm f = new FrequenciaForm();
                f.setBeneficiarioId(ids[i]);
                f.setProjetoId(i < 4 ? a.getId() : b.getId());
                f.setData(LocalDate.now().minusDays(dia * 2L));
                f.setStatus((i + dia) % 4 == 0 ? StatusPresenca.AUSENTE : StatusPresenca.PRESENTE);
                frequenciaService.registrar(f, "demo");
            }
        }
    }

    private static ProjetoForm projeto(String nome, String descricao) {
        ProjetoForm form = new ProjetoForm();
        form.setNome(nome);
        form.setDescricao(descricao);
        return form;
    }
}
