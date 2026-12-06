package br.org.casadocristoredentor.gestaosocial.service;

/** Violação de regra de negócio. {@code campo} indica o campo do formulário relacionado (pode ser nulo). */
public class RegraNegocioException extends RuntimeException {

    private final String campo;

    public RegraNegocioException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
