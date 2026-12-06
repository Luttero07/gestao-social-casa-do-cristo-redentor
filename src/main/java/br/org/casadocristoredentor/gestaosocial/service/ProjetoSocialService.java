package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.dto.ProjetoForm;
import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import br.org.casadocristoredentor.gestaosocial.model.TextoNormalizado;
import br.org.casadocristoredentor.gestaosocial.repository.ProjetoSocialRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjetoSocialService {

    private final ProjetoSocialRepository repository;

    public ProjetoSocialService(ProjetoSocialRepository repository) {
        this.repository = repository;
    }

    public List<ProjetoSocial> listarTodos() {
        return repository.findAllByOrderByNomeAsc();
    }

    public List<ProjetoSocial> listarAtivos() {
        return repository.findByAtivoTrueOrderByNomeAsc();
    }

    public ProjetoSocial buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Projeto social não encontrado."));
    }

    /** Busca um projeto ativo para vincular a um cadastro ou registro. */
    public ProjetoSocial buscarAtivo(Long id, String campo) {
        ProjetoSocial projeto = repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException(campo, "O projeto selecionado não existe."));
        if (!projeto.isAtivo()) {
            throw new RegraNegocioException(campo, "O projeto selecionado está inativo. Escolha um projeto ativo.");
        }
        return projeto;
    }

    @Transactional
    public ProjetoSocial criar(ProjetoForm form) {
        String nome = TextoNormalizado.limpar(form.getNome());
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw nomeEmUso();
        }
        String descricao = form.getDescricao() == null || form.getDescricao().isBlank() ? null : form.getDescricao().trim();
        try {
            return repository.saveAndFlush(new ProjetoSocial(nome, descricao));
        } catch (DataIntegrityViolationException e) {
            throw nomeEmUso();
        }
    }

    @Transactional
    public ProjetoSocial alternarAtivo(Long id) {
        ProjetoSocial projeto = buscar(id);
        projeto.setAtivo(!projeto.isAtivo());
        return projeto;
    }

    private RegraNegocioException nomeEmUso() {
        return new RegraNegocioException("nome", "Já existe um projeto com este nome.");
    }
}
