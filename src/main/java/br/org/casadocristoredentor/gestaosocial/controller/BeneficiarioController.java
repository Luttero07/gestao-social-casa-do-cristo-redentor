package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioForm;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import br.org.casadocristoredentor.gestaosocial.service.BeneficiarioService;
import br.org.casadocristoredentor.gestaosocial.service.FrequenciaService;
import br.org.casadocristoredentor.gestaosocial.service.ProjetoSocialService;
import br.org.casadocristoredentor.gestaosocial.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/beneficiarios")
public class BeneficiarioController {

    static final String MSG_ERRO_FORM =
            "Não foi possível salvar o cadastro. Verifique os campos destacados e tente novamente.";

    private final BeneficiarioService beneficiarioService;
    private final ProjetoSocialService projetoService;
    private final FrequenciaService frequenciaService;

    public BeneficiarioController(BeneficiarioService beneficiarioService,
                                  ProjetoSocialService projetoService,
                                  FrequenciaService frequenciaService) {
        this.beneficiarioService = beneficiarioService;
        this.projetoService = projetoService;
        this.frequenciaService = frequenciaService;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String nome,
                         @RequestParam(required = false) Long projetoId,
                         @RequestParam(defaultValue = "0") int pagina,
                         Model model) {
        model.addAttribute("pagina", beneficiarioService.pesquisar(nome, projetoId, pagina));
        model.addAttribute("nome", nome);
        model.addAttribute("projetoId", projetoId);
        model.addAttribute("projetos", projetoService.listarTodos());
        return "beneficiarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        return formulario(model, new BeneficiarioForm());
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("form") BeneficiarioForm form, BindingResult result,
                            Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Beneficiario salvo = beneficiarioService.cadastrar(form);
                redirect.addFlashAttribute("sucesso",
                        "Cadastro realizado com sucesso! O beneficiário foi registrado no sistema.");
                redirect.addFlashAttribute("novoCadastro", true);
                return "redirect:/beneficiarios/" + salvo.getId();
            } catch (RegraNegocioException e) {
                FormularioErros.registrar(result, e);
            }
        }
        model.addAttribute("erro", MSG_ERRO_FORM);
        return formulario(model, form);
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, @RequestParam(defaultValue = "0") int pagina, Model model) {
        model.addAttribute("beneficiario", beneficiarioService.buscar(id));
        model.addAttribute("historico", frequenciaService.historicoDoBeneficiario(id, pagina));
        model.addAttribute("presencas", frequenciaService.contarPorStatus(id, StatusPresenca.PRESENTE));
        model.addAttribute("ausencias", frequenciaService.contarPorStatus(id, StatusPresenca.AUSENTE));
        return "beneficiarios/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, BeneficiarioForm.de(beneficiarioService.buscar(id)));
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") BeneficiarioForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                beneficiarioService.atualizar(id, form);
                redirect.addFlashAttribute("sucesso", "Dados do beneficiário atualizados com sucesso.");
                return "redirect:/beneficiarios/" + id;
            } catch (RegraNegocioException e) {
                FormularioErros.registrar(result, e);
            }
        }
        model.addAttribute("erro", MSG_ERRO_FORM);
        return formulario(model, form);
    }

    @PostMapping("/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirect) {
        Beneficiario b = beneficiarioService.alternarAtivo(id);
        redirect.addFlashAttribute("sucesso", b.isAtivo()
                ? "Cadastro reativado. O beneficiário volta a aparecer no registro de frequência."
                : "Cadastro inativado. O histórico foi mantido e o cadastro pode ser reativado a qualquer momento.");
        return "redirect:/beneficiarios/" + id;
    }

    private String formulario(Model model, BeneficiarioForm form) {
        model.addAttribute("form", form);
        model.addAttribute("projetos", projetoService.listarAtivos());
        model.addAttribute("telefoneObrigatorio", beneficiarioService.isTelefoneObrigatorio());
        return "beneficiarios/form";
    }
}
