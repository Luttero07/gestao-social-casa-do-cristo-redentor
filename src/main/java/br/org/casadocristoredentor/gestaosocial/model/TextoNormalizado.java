package br.org.casadocristoredentor.gestaosocial.model;

import java.text.Normalizer;
import java.util.Locale;

/** Normaliza nomes para busca e detecção de duplicidade (sem acentos, minúsculas, espaços únicos). */
public final class TextoNormalizado {

    private TextoNormalizado() {
    }

    public static String de(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /** Remove espaços extras mantendo a grafia original. */
    public static String limpar(String texto) {
        return texto == null ? null : texto.trim().replaceAll("\\s+", " ");
    }
}
