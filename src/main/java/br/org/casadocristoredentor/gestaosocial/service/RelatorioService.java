package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.dto.RelatorioGeral;
import br.org.casadocristoredentor.gestaosocial.dto.ResumoProjeto;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import br.org.casadocristoredentor.gestaosocial.repository.BeneficiarioRepository;
import br.org.casadocristoredentor.gestaosocial.repository.ProjetoSocialRepository;
import br.org.casadocristoredentor.gestaosocial.repository.RegistroFrequenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final BeneficiarioRepository beneficiarioRepository;
    private final ProjetoSocialRepository projetoRepository;
    private final RegistroFrequenciaRepository frequenciaRepository;

    public RelatorioService(BeneficiarioRepository beneficiarioRepository,
                            ProjetoSocialRepository projetoRepository,
                            RegistroFrequenciaRepository frequenciaRepository) {
        this.beneficiarioRepository = beneficiarioRepository;
        this.projetoRepository = projetoRepository;
        this.frequenciaRepository = frequenciaRepository;
    }

    /** Gera o relatório consolidado do período. Sem datas, usa o mês corrente. */
    public RelatorioGeral gerar(LocalDate inicio, LocalDate fim) {
        LocalDate hoje = LocalDate.now();
        LocalDate ini = inicio != null ? inicio : hoje.withDayOfMonth(1);
        LocalDate f = fim != null ? fim : hoje.withDayOfMonth(hoje.lengthOfMonth());
        if (ini.isAfter(f)) {
            throw new RegraNegocioException("inicio", "A data inicial deve ser anterior ou igual à data final.");
        }

        Map<Long, Long> ativosPorProjeto = new HashMap<>();
        for (Object[] linha : beneficiarioRepository.contarAtivosPorProjeto()) {
            ativosPorProjeto.put((Long) linha[0], (Long) linha[1]);
        }
        Map<Long, long[]> frequenciaPorProjeto = new HashMap<>();
        long presencas = 0;
        long ausencias = 0;
        for (Object[] linha : frequenciaRepository.contarPorProjetoEStatus(ini, f)) {
            long[] contagem = frequenciaPorProjeto.computeIfAbsent((Long) linha[0], k -> new long[2]);
            long quantidade = (Long) linha[2];
            if (linha[1] == StatusPresenca.PRESENTE) {
                contagem[0] += quantidade;
                presencas += quantidade;
            } else {
                contagem[1] += quantidade;
                ausencias += quantidade;
            }
        }

        List<ResumoProjeto> porProjeto = projetoRepository.findAllByOrderByNomeAsc().stream()
                .map(p -> resumo(p, ativosPorProjeto, frequenciaPorProjeto))
                .toList();

        return new RelatorioGeral(ini, f,
                beneficiarioRepository.count(),
                beneficiarioRepository.countByAtivoTrue(),
                presencas + ausencias, presencas, ausencias,
                frequenciaRepository.contarBeneficiariosAtivosAtendidos(ini, f),
                porProjeto);
    }

    private ResumoProjeto resumo(ProjetoSocial p, Map<Long, Long> ativos, Map<Long, long[]> frequencia) {
        long[] contagem = frequencia.getOrDefault(p.getId(), new long[2]);
        return new ResumoProjeto(p.getId(), p.getNome(), p.isAtivo(),
                ativos.getOrDefault(p.getId(), 0L), contagem[0], contagem[1]);
    }
}
