package br.org.casadocristoredentor.gestaosocial.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextoNormalizadoTest {

    @Test
    void removeAcentosEspacosEMaiusculas() {
        assertThat(TextoNormalizado.de("  JOÃO   da  Conceição ")).isEqualTo("joao da conceicao");
        assertThat(TextoNormalizado.de(null)).isEmpty();
        assertThat(TextoNormalizado.limpar("  Ana   Maria ")).isEqualTo("Ana Maria");
    }
}
