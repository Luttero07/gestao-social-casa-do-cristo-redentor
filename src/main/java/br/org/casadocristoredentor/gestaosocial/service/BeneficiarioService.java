package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.config.GestaoSocialProperties;
import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioForm;
import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioOpcao;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import br.org.casadocristoredentor.gestaosocial.model.TextoNormalizado;
import br.org.casadocristoredentor.gestaosocial.repository.BeneficiarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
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
                               GestaoSocialProperties propriedades) {
        this.repository = repository;
        this.projetoService = projetoService;
        this.telefoneObrigatorio = propriedades.beneficiario().telefoneObrigatorio();
        this.tamanhoPagina = propriedades.listagem().tamanhoPagina();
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
        try {
            // saveAndFlush força o INSERT agora: se outro funcionário gravou o mesmo cadastro
            // entre a verificação acima e este ponto, a restrição única do banco é traduzida
            // na mesma mensagem amigável, em vez de um erro 500.
            return repository.saveAndFlush(beneficiario);
        } catch (DataIntegrityViolationException e) {
            throw duplicado();
        }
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
        try {
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw duplicado();
        }
        return beneficiario;
    }

    @Transactional
    public Beneficiario alternarAtivo(Long id) {
        Beneficiario beneficiario = buscar(id);
        beneficiario.setAtivo(!beneficiario.isAtivo());
        return beneficiario;
    }

    /** Copia os dados do formulário para a entidade. As validações já foram feitas por quem chama. */
    private void preencher(Beneficiario beneficiario, BeneficiarioForm form) {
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
