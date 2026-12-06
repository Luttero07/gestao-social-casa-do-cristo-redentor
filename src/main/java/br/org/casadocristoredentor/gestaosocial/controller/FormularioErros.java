package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.service.RegraNegocioException;
import org.springframework.validation.BindingResult;

/** Converte erros de regra de negócio em mensagens associadas aos campos do formulário. */
final class FormularioErros {

    private FormularioErros() {
    }

    static void registrar(BindingResult result, RegraNegocioException e) {
        if (e.getCampo() != null) {
            result.rejectValue(e.getCampo(), "regraNegocio", e.getMessage());
        } else {
            result.reject("regraNegocio", e.getMessage());
        }
    }
}
