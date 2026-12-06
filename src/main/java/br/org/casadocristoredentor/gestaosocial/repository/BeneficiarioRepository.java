package br.org.casadocristoredentor.gestaosocial.repository;

import br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioOpcao;
import br.org.casadocristoredentor.gestaosocial.model.Beneficiario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

    /** Pesquisa paginada por parte do nome (normalizado) e, opcionalmente, por projeto. */
    @EntityGraph(attributePaths = "projeto")
    @Query("""
            select b from Beneficiario b
            where b.nomeNormalizado like concat('%', :nome, '%')
              and (:projetoId is null or b.projeto.id = :projetoId)
            """)
    Page<Beneficiario> pesquisar(@Param("nome") String nomeNormalizado,
                                 @Param("projetoId") Long projetoId,
                                 Pageable pageable);

    @EntityGraph(attributePaths = "projeto")
    Optional<Beneficiario> findWithProjetoById(Long id);

    boolean existsByNomeNormalizadoAndDataNascimento(String nomeNormalizado, LocalDate dataNascimento);

    boolean existsByNomeNormalizadoAndDataNascimentoAndIdNot(String nomeNormalizado, LocalDate dataNascimento, Long id);

    @Query("""
            select new br.org.casadocristoredentor.gestaosocial.dto.BeneficiarioOpcao(b.id, b.nomeCompleto, p.id, p.nome)
            from Beneficiario b join b.projeto p
            where b.ativo = true
            order by b.nomeCompleto
            """)
    List<BeneficiarioOpcao> listarOpcoesAtivas();

    long countByAtivoTrue();

    /** Retorna pares [projetoId, quantidade de beneficiários ativos]. */
    @Query("select b.projeto.id, count(b) from Beneficiario b where b.ativo = true group by b.projeto.id")
    List<Object[]> contarAtivosPorProjeto();
}
