package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.dto.ProjetoForm;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.service.ProjetoSocialService;
import br.org.casadocristoredentor.gestaosocial.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Cadastro dos projetos sociais (somente administradores). */
@Controller
@RequestMapping("/projetos")
public class ProjetoController {

    private final ProjetoSocialService projetoService;

    public ProjetoController(ProjetoSocialService projetoService) {
        this.projetoService = projetoService;
    }

    @GetMapping
    public String listar(Model model) {
        return pagina(model, new ProjetoForm());
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("form") ProjetoForm form, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                ProjetoSocial p = projetoService.criar(form);
                redirect.addFlashAttribute("sucesso", "Projeto \"" + p.getNome() + "\" cadastrado com sucesso.");
                return "redirect:/projetos";
            } catch (RegraNegocioException e) {
                FormularioErros.registrar(result, e);
            }
        }
        model.addAttribute("erro", "Não foi possível cadastrar o projeto. Verifique os campos destacados.");
        return pagina(model, form);
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirect) {
        ProjetoSocial p = projetoService.alternarAtivo(id);
        redirect.addFlashAttribute("sucesso", "Projeto \"" + p.getNome() + "\" " + (p.isAtivo() ? "ativado." : "desativado."));
        return "redirect:/projetos";
    }

    private String pagina(Model model, ProjetoForm form) {
        model.addAttribute("form", form);
        model.addAttribute("projetos", projetoService.listarTodos());
        return "projetos/lista";
    }
}
