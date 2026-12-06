package br.org.casadocristoredentor.gestaosocial.repository;

import br.org.casadocristoredentor.gestaosocial.model.ProjetoSocial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjetoSocialRepository extends JpaRepository<ProjetoSocial, Long> {

    List<ProjetoSocial> findAllByOrderByNomeAsc();

    List<ProjetoSocial> findByAtivoTrueOrderByNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);
}
