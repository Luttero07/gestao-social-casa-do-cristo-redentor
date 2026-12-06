package br.org.casadocristoredentor.gestaosocial.service;

import br.org.casadocristoredentor.gestaosocial.dto.UsuarioForm;
import br.org.casadocristoredentor.gestaosocial.model.Perfil;
import br.org.casadocristoredentor.gestaosocial.model.Usuario;
import br.org.casadocristoredentor.gestaosocial.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    public String nomeDe(String username) {
        return repository.findByUsername(username).map(Usuario::getNome).orElse(username);
    }

    public boolean existeAlgumUsuario() {
        return repository.count() > 0;
    }

    @Transactional
    public Usuario criar(UsuarioForm form) {
        String username = form.getUsername().trim().toLowerCase();
        if (repository.existsByUsernameIgnoreCase(username)) {
            throw usernameEmUso();
        }
        try {
            return repository.saveAndFlush(new Usuario(form.getNome().trim(), username,
                    passwordEncoder.encode(form.getSenha()), form.getPerfil()));
        } catch (DataIntegrityViolationException e) {
            throw usernameEmUso();
        }
    }

    @Transactional
    public Usuario criarAdministrador(String nome, String username, String senha) {
        return repository.save(new Usuario(nome, username, passwordEncoder.encode(senha), Perfil.ADMIN));
    }

    /** Ativa ou desativa o acesso. Um usuário não pode desativar a si mesmo. */
    @Transactional
    public Usuario alternarAtivo(Long id, String usuarioLogado) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
        if (usuario.getUsername().equals(usuarioLogado)) {
            throw new RegraNegocioException(null, "Você não pode desativar o seu próprio acesso.");
        }
        usuario.setAtivo(!usuario.isAtivo());
        return usuario;
    }

    private RegraNegocioException usernameEmUso() {
        return new RegraNegocioException("username", "Este nome de usuário já está em uso.");
    }
}
