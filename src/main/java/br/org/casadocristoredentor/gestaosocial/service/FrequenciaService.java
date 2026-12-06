package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.config.GestaoSocialProperties;
import br.org.casadocristoredentor.gestaosocial.dto.FiltroHistorico;
import br.org.casadocristoredentor.gestaosocial.dto.FrequenciaForm;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.model.RegistroFrequencia;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import br.org.casadocristoredentor.gestaosocial.model.TextoNormalizado;
import br.org.casadocristoredentor.gestaosocial.repository.RegistroFrequenciaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class FrequenciaService {

    private static final LocalDate INICIO_PADRAO = LocalDate.of(1900, 1, 1);
    private static final LocalDate FIM_PADRAO = LocalDate.of(9999, 12, 31);
    private static final Sort ORDEM_HISTORICO = Sort.by(Sort.Order.desc("data"), Sort.Order.desc("id"));

    private final RegistroFrequenciaRepository repository;
    private final BeneficiarioService beneficiarioService;
    private final ProjetoSocialService projetoService;
    private final int tamanhoPagina;

    public FrequenciaService(RegistroFrequenciaRepository repository,
                             BeneficiarioService beneficiarioService,
                             ProjetoSocialService projetoService,
                             GestaoSocialProperties propriedades) {
        this.repository = repository;
        this.beneficiarioService = beneficiarioService;
        this.projetoService = projetoService;
        this.tamanhoPagina = propriedades.listagem().tamanhoPagina();
    }

    @Transactional
    public RegistroFrequencia registrar(FrequenciaForm form, String usuario) {
        if (form.getData() == null) {
            throw new RegraNegocioException("data", "Informe a data do registro.");
        }
        if (form.getData().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("data", "A data do registro não pode ser uma data futura.");
        }
        Beneficiario beneficiario;
        try {
            beneficiario = beneficiarioService.buscar(form.getBeneficiarioId());
        } catch (RegistroNaoEncontradoException e) {
            throw new RegraNegocioException("beneficiarioId", "O beneficiário selecionado não existe.");
        }
        if (!beneficiario.isAtivo()) {
            throw new RegraNegocioException("beneficiarioId",
                    "Este beneficiário está inativo. Reative o cadastro antes de registrar frequência.");
        }
        ProjetoSocial projeto = projetoService.buscarAtivo(form.getProjetoId(), "projetoId");
        if (repository.existsByBeneficiarioIdAndProjetoIdAndData(beneficiario.getId(), projeto.getId(), form.getData())) {
            throw registroDuplicado();
        }
        String observacao = form.getObservacao() == null || form.getObservacao().isBlank()
                ? null : form.getObservacao().trim();
        try {
            return repository.saveAndFlush(new RegistroFrequencia(beneficiario, projeto, form.getData(),
                    form.getStatus(), observacao, usuario));
        } catch (DataIntegrityViolationException e) {
            // Registro simultâneo do mesmo beneficiário/projeto/data (restrição única do banco).
            throw registroDuplicado();
        }
    }

    public Page<RegistroFrequencia> pesquisarHistorico(FiltroHistorico filtro, int pagina) {
        LocalDate inicio = filtro.getInicio() != null ? filtro.getInicio() : INICIO_PADRAO;
        LocalDate fim = filtro.getFim() != null ? filtro.getFim() : FIM_PADRAO;
        if (inicio.isAfter(fim)) {
            throw new RegraNegocioException("inicio", "A data inicial deve ser anterior ou igual à data final.");
        }
        return repository.pesquisarHistorico(TextoNormalizado.de(filtro.getNome()), filtro.getProjetoId(),
                inicio, fim, PageRequest.of(Math.max(pagina, 0), tamanhoPagina, ORDEM_HISTORICO));
    }

    public Page<RegistroFrequencia> historicoDoBeneficiario(Long beneficiarioId, int pagina) {
        return repository.findByBeneficiarioId(beneficiarioId,
                PageRequest.of(Math.max(pagina, 0), tamanhoPagina, ORDEM_HISTORICO));
    }

    public long contarPorStatus(Long beneficiarioId, StatusPresenca status) {
        return repository.countByBeneficiarioIdAndStatus(beneficiarioId, status);
    }

    public long contarTotal() {
        return repository.count();
    }

    private RegraNegocioException registroDuplicado() {
        return new RegraNegocioException("data",
                "Já existe um registro de frequência deste beneficiário neste projeto e nesta data.");
    }
}
