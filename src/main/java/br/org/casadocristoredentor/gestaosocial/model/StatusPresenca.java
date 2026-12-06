package br.org.casadocristoredentor.gestaosocial.model;

public enum StatusPresenca {
    PRESENTE("Presente"),
    AUSENTE("Ausente");

    private final String descricao;

    StatusPresenca(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
