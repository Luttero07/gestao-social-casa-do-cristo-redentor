package br.org.casadocristoredentor.gestaosocial.repository;

import br.org.casadocristoredentor.gestaosocial.model.RegistroFrequencia;
import br.org.casadocristoredentor.gestaosocial.model.StatusPresenca;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RegistroFrequenciaRepository extends JpaRepository<RegistroFrequencia, Long> {

    boolean existsByBeneficiarioIdAndProjetoIdAndData(Long beneficiarioId, Long projetoId, LocalDate data);

    @EntityGraph(attributePaths = {"beneficiario", "projeto"})
    @Query("""
            select r from RegistroFrequencia r
            where r.beneficiario.nomeNormalizado like concat('%', :nome, '%')
              and (:projetoId is null or r.projeto.id = :projetoId)
              and r.data between :inicio and :fim
            """)
    Page<RegistroFrequencia> pesquisarHistorico(@Param("nome") String nomeNormalizado,
                                                @Param("projetoId") Long projetoId,
                                                @Param("inicio") LocalDate inicio,
                                                @Param("fim") LocalDate fim,
                                                Pageable pageable);

    @EntityGraph(attributePaths = "projeto")
    Page<RegistroFrequencia> findByBeneficiarioId(Long beneficiarioId, Pageable pageable);

    long countByBeneficiarioIdAndStatus(Long beneficiarioId, StatusPresenca status);

    /** Retorna linhas [projetoId, status, quantidade] no período. */
    @Query("""
            select r.projeto.id, r.status, count(r) from RegistroFrequencia r
            where r.data between :inicio and :fim
            group by r.projeto.id, r.status
            """)
    List<Object[]> contarPorProjetoEStatus(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
            select count(distinct r.beneficiario.id) from RegistroFrequencia r
            where r.beneficiario.ativo = true and r.data between :inicio and :fim
            """)
    long contarBeneficiariosAtivosAtendidos(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}
