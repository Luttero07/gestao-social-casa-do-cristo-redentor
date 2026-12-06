package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.dto.FiltroHistorico;
import br.org.casadocristoredentor.gestaosocial.dto.FrequenciaForm;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.RegistroFrequencia;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import br.org.casadocristoredentor.gestaosocial.service.BeneficiarioService;
import br.org.casadocristoredentor.gestaosocial.service.FrequenciaService;
import br.org.casadocristoredentor.gestaosocial.service.ProjetoSocialService;
import br.org.casadocristoredentor.gestaosocial.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/frequencia")
public class FrequenciaController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final FrequenciaService frequenciaService;
    private final BeneficiarioService beneficiarioService;
    private final ProjetoSocialService projetoService;

    public FrequenciaController(FrequenciaService frequenciaService,
                                BeneficiarioService beneficiarioService,
                                ProjetoSocialService projetoService) {
        this.frequenciaService = frequenciaService;
        this.beneficiarioService = beneficiarioService;
        this.projetoService = projetoService;
    }

    @GetMapping("/novo")
    public String novo(@RequestParam(required = false) Long beneficiarioId, Model model) {
        FrequenciaForm form = new FrequenciaForm();
        if (beneficiarioId != null) {
            Beneficiario b = beneficiarioService.buscar(beneficiarioId);
            form.setBeneficiarioId(b.getId());
            form.setProjetoId(b.getProjeto().getId());
        }
        return formulario(model, form);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("form") FrequenciaForm form, BindingResult result,
                            Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                RegistroFrequencia r = frequenciaService.registrar(form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Frequência registrada com sucesso: %s – %s em %s."
                        .formatted(r.getBeneficiario().getNomeCompleto(), r.getStatus().getDescricao(),
                                r.getData().format(FORMATO_DATA)));
                redirect.addFlashAttribute("ultimoProjetoId", r.getProjeto().getId());
                redirect.addFlashAttribute("ultimaData", r.getData());
                return "redirect:/frequencia/novo";
            } catch (RegraNegocioException e) {
                FormularioErros.registrar(result, e);
            }
        }
        model.addAttribute("erro",
                "Não foi possível registrar a frequência. Verifique os campos destacados e tente novamente.");
        return formulario(model, form);
    }

    @GetMapping("/historico")
    public String historico(@ModelAttribute("filtro") FiltroHistorico filtro,
                            @RequestParam(defaultValue = "0") int pagina, Model model) {
        Page<RegistroFrequencia> resultado;
        try {
            resultado = frequenciaService.pesquisarHistorico(filtro, pagina);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            resultado = Page.empty();
        }
        model.addAttribute("pagina", resultado);
        model.addAttribute("projetos", projetoService.listarTodos());
        return "frequencia/historico";
    }

    private String formulario(Model model, FrequenciaForm form) {
        // Após um registro, mantém projeto e data para agilizar lançamentos em sequência.
        if (form.getProjetoId() == null && model.getAttribute("ultimoProjetoId") instanceof Long id) {
            form.setProjetoId(id);
        }
        if (model.getAttribute("ultimaData") instanceof LocalDate data) {
            form.setData(data);
        }
        model.addAttribute("form", form);
        model.addAttribute("beneficiarios", beneficiarioService.listarOpcoesAtivas());
        model.addAttribute("projetos", projetoService.listarAtivos());
        model.addAttribute("statusOpcoes", StatusPresenca.values());
        return "frequencia/form";
    }
}
