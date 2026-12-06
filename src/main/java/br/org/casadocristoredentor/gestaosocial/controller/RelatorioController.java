package br.org.casadocristoredentor.gestaosocial.controller;

import br.org.casadocristoredentor.gestaosocial.service.RegraNegocioException;
import br.org.casadocristoredentor.gestaosocial.service.RelatorioService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping
    public String relatorio(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
                            Model model) {
        try {
            model.addAttribute("relatorio", relatorioService.gerar(inicio, fim));
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage() + " Exibindo o mês atual.");
            model.addAttribute("relatorio", relatorioService.gerar(null, null));
        }
        return "relatorios/index";
    }
}
