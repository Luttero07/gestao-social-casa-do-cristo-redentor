package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.service.RegistroNaoEncontradoException;
import br.org.casadocristoredentor.gestaosocial.config.UsuarioAutenticado;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Disponibiliza dados comuns a todas as telas (usuário autenticado, rota atual) e trata erros. */
@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute
    public void dadosComuns(Model model, HttpServletRequest request) {
        model.addAttribute("rotaAtual", request.getRequestURI().substring(request.getContextPath().length()));
        // URL atual sem o parâmetro "pagina", usada pelos links de paginação.
        var uri = ServletUriComponentsBuilder.fromRequest(request)
                .replaceQueryParam("pagina").replaceQueryParam("_csrf").build();
        String query = uri.getQuery();
        model.addAttribute("urlPaginacao", uri.getPath() + (query == null || query.isEmpty() ? "?" : "?" + query + "&"));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            // O nome vem da sessão (UsuarioAutenticado), sem consultar o banco a cada requisição.
            String nome = auth.getPrincipal() instanceof UsuarioAutenticado u ? u.getNome() : auth.getName();
            model.addAttribute("usuarioNome", nome);
            model.addAttribute("usuarioAdmin", auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
        }
    }

    @ExceptionHandler(RegistroNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String naoEncontrado(RegistroNaoEncontradoException e, Model model, HttpServletRequest request) {
        dadosComuns(model, request);
        model.addAttribute("mensagem", e.getMessage());
        return "error/404";
    }
}
