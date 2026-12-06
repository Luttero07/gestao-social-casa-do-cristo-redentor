package br.org.casadocristoredentor.gestaosocial.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Dados consolidados exibidos na tela de relatórios.
 *
 * @param beneficiariosAtendidosNoPeriodo beneficiários ativos com ao menos um registro de frequência no período
 */
public record RelatorioGeral(LocalDate inicio, LocalDate fim,
                             long totalBeneficiarios, long beneficiariosAtivos,
                             long registrosNoPeriodo, long presencasNoPeriodo, long ausenciasNoPeriodo,
                             long beneficiariosAtendidosNoPeriodo,
                             List<ResumoProjeto> porProjeto) {

    /** Indicador: proporção de beneficiários ativos com atendimento registrado no período (0–100). */
    public int percentualAtivosAtendidos() {
        return beneficiariosAtivos == 0 ? 0
                : (int) Math.round(beneficiariosAtendidosNoPeriodo * 100.0 / beneficiariosAtivos);
    }
}
