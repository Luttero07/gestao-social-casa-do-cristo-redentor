package br.org.casadocristoredentor.gestaosocial.dto;

/** Projeção leve usada nas listas de seleção (evita carregar entidades completas). */
public record BeneficiarioOpcao(Long id, String nomeCompleto, Long projetoId, String projetoNome) {
}
