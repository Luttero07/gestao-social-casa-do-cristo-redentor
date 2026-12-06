package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.dto.UsuarioForm;
import br.org.casadocristoredentor.gestaosocial.model.Perfil;
import br.org.casadocristoredentor.gestaosocial.model.Usuario;
import br.org.casadocristoredentor.gestaosocial.service.RegraNegocioException;
import br.org.casadocristoredentor.gestaosocial.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Gestão dos acessos dos funcionários (somente administradores). */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        return pagina(model, new UsuarioForm());
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Usuario u = usuarioService.criar(form);
                redirect.addFlashAttribute("sucesso", "Acesso criado para " + u.getNome() + " (usuário: " + u.getUsername() + ").");
                return "redirect:/usuarios";
            } catch (RegraNegocioException e) {
                FormularioErros.registrar(result, e);
            }
        }
        form.setSenha(null);
        return pagina(model, form);
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            Usuario u = usuarioService.alternarAtivo(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Acesso de " + u.getNome() + (u.isAtivo() ? " reativado." : " desativado."));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    private String pagina(Model model, UsuarioForm form) {
        model.addAttribute("form", form);
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("perfis", Perfil.values());
        return "usuarios/lista";
    }
}
