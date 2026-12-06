package br.org.casadocristoredentor.gestaosocial.config;

import br.org.casadocristoredentor.gestaosocial.model.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/**
 * Usuário autenticado guardado na sessão. Além dos dados exigidos pelo Spring Security,
 * mantém o nome de exibição, evitando uma consulta ao banco a cada página aberta.
 */
public class UsuarioAutenticado extends User {

    private final String nome;

    public UsuarioAutenticado(Usuario usuario) {
        super(usuario.getUsername(), usuario.getSenhaHash(), usuario.isAtivo(), true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())));
        this.nome = usuario.getNome();
    }

    public String getNome() {
        return nome;
    }
}
