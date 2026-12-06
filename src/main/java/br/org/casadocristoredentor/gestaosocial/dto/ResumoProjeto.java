package br.org.casadocristoredentor.gestaosocial.dto;

/** Linha do relatório consolidado por projeto social. */
public record ResumoProjeto(Long projetoId, String nome, boolean ativo,
                            long beneficiariosAtivos, long presencas, long ausencias) {

    public long totalRegistros() {
        return presencas + ausencias;
    }

    /** Percentual de presença (0–100) ou -1 quando não há registros. */
    public int taxaPresenca() {
        long total = totalRegistros();
        return total == 0 ? -1 : (int) Math.round(presencas * 100.0 / total);
    }
}
