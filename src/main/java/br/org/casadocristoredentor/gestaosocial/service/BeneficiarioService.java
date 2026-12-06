package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioForm;
import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioOpcao;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.TextoNormalizado;
import br.org.casadocristoredentor.gestaosocial.repository.BeneficiarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BeneficiarioService {

    static final LocalDate DATA_NASCIMENTO_MINIMA = LocalDate.of(1900, 1, 1);

    private final BeneficiarioRepository repository;
    private final ProjetoSocialService projetoService;
    private final boolean telefoneObrigatorio;
    private final int tamanhoPagina;

    public BeneficiarioService(BeneficiarioRepository repository,
                               ProjetoSocialService projetoService,
                               @Value("${app.beneficiario.telefone-obrigatorio:false}") boolean telefoneObrigatorio,
                               @Value("${app.listagem.tamanho-pagina:20}") int tamanhoPagina) {
        this.repository = repository;
        this.projetoService = projetoService;
        this.telefoneObrigatorio = telefoneObrigatorio;
        this.tamanhoPagina = tamanhoPagina;
    }

    public boolean isTelefoneObrigatorio() {
        return telefoneObrigatorio;
    }

    public Page<Beneficiario> pesquisar(String nome, Long projetoId, int pagina) {
        PageRequest pageRequest = PageRequest.of(Math.max(pagina, 0), tamanhoPagina, Sort.by("nomeCompleto"));
        return repository.pesquisar(TextoNormalizado.de(nome), projetoId, pageRequest);
    }

    public Beneficiario buscar(Long id) {
        return repository.findWithProjetoById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Beneficiário não encontrado."));
    }

    public List<BeneficiarioOpcao> listarOpcoesAtivas() {
        return repository.listarOpcoesAtivas();
    }

    public long contarTotal() {
        return repository.count();
    }

    @Transactional
    public Beneficiario cadastrar(BeneficiarioForm form) {
        validarDataNascimento(form.getDataNascimento());
        if (repository.existsByNomeNormalizadoAndDataNascimento(TextoNormalizado.de(form.getNomeCompleto()),
                form.getDataNascimento())) {
            throw duplicado();
        }
        Beneficiario beneficiario = new Beneficiario();
        preencher(beneficiario, form);
        return repository.save(beneficiario);
    }

    @Transactional
    public Beneficiario atualizar(Long id, BeneficiarioForm form) {
        Beneficiario beneficiario = buscar(id);
        validarDataNascimento(form.getDataNascimento());
        // A verificação ocorre ANTES de alterar a entidade, evitando que o flush automático
        // dispare a restrição única do banco em vez da mensagem amigável.
        if (repository.existsByNomeNormalizadoAndDataNascimentoAndIdNot(TextoNormalizado.de(form.getNomeCompleto()),
                form.getDataNascimento(), id)) {
            throw duplicado();
        }
        preencher(beneficiario, form);
        return beneficiario;
    }

    @Transactional
    public Beneficiario alternarAtivo(Long id) {
        Beneficiario beneficiario = buscar(id);
        beneficiario.setAtivo(!beneficiario.isAtivo());
        return beneficiario;
    }

    private void preencher(Beneficiario beneficiario, BeneficiarioForm form) {
        validarDataNascimento(form.getDataNascimento());
        beneficiario.setNomeCompleto(form.getNomeCompleto());
        beneficiario.setDataNascimento(form.getDataNascimento());
        beneficiario.setTelefone(normalizarTelefone(form.getTelefone()));
        boolean mudouProjeto = beneficiario.getProjeto() == null
                || !beneficiario.getProjeto().getId().equals(form.getProjetoId());
        if (mudouProjeto) {
            beneficiario.setProjeto(projetoService.buscarAtivo(form.getProjetoId(), "projetoId"));
        }
    }

    private void validarDataNascimento(LocalDate data) {
        if (data == null) {
            throw new RegraNegocioException("dataNascimento", "Informe a data de nascimento.");
        }
        if (!data.isBefore(LocalDate.now())) {
            throw new RegraNegocioException("dataNascimento", "A data de nascimento deve ser anterior à data de hoje.");
        }
        if (data.isBefore(DATA_NASCIMENTO_MINIMA)) {
            throw new RegraNegocioException("dataNascimento", "Data de nascimento inválida. Verifique o ano informado.");
        }
    }

    /** Aceita formatos como (11) 91234-5678 e armazena apenas os dígitos. */
    String normalizarTelefone(String telefone) {
        String digitos = telefone == null ? "" : telefone.replaceAll("\\D", "");
        if (digitos.isEmpty()) {
            if (telefoneObrigatorio) {
                throw new RegraNegocioException("telefone", "Informe o telefone com DDD.");
            }
            return null;
        }
        if (digitos.length() != 10 && digitos.length() != 11) {
            throw new RegraNegocioException("telefone",
                    "Telefone inválido. Informe DDD + número, por exemplo (11) 91234-5678.");
        }
        if (digitos.charAt(0) == '0') {
            throw new RegraNegocioException("telefone", "Telefone inválido: o DDD não pode começar com 0.");
        }
        return digitos;
    }

    private RegraNegocioException duplicado() {
        return new RegraNegocioException("nomeCompleto",
                "Já existe um beneficiário cadastrado com este nome e data de nascimento. "
                        + "Pesquise na lista de beneficiários antes de cadastrar novamente.");
    }
}
