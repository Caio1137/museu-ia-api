package br.com.museuia.api.repository;

import br.com.museuia.api.model.Interacao;
import br.com.museuia.api.model.TipoEvento;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acesso às interações. As consultas agregadas devolvem projeções (interfaces abaixo),
 * para que o banco faça a contagem em vez de carregar todas as linhas na memória.
 */
public interface InteracaoRepository extends JpaRepository<Interacao, Long>, JpaSpecificationExecutor<Interacao> {

    List<Interacao> findBySessaoIdOrderByOcorridoEmAsc(UUID sessaoId);

    @Query("select i.tipoEvento as tipoEvento, count(i) as total from Interacao i group by i.tipoEvento")
    List<ContagemPorTipo> contarPorTipo();

    @Query("""
        select i.periodo as periodo, count(i) as total
        from Interacao i
        where i.tipoEvento = :tipo and i.periodo is not null
        group by i.periodo
        """)
    List<ContagemPorPeriodo> contarPorPeriodo(@Param("tipo") TipoEvento tipo);

    @Query("""
        select i.periodo as periodo, count(i) as total
        from Interacao i
        where i.tipoEvento = :tipo and i.correta = true and i.periodo is not null
        group by i.periodo
        """)
    List<ContagemPorPeriodo> contarAcertosPorPeriodo(@Param("tipo") TipoEvento tipo);

    @Query("""
        select i.desafioId as desafioId, count(i) as respostas,
               sum(case when i.correta = true then 1 else 0 end) as acertos
        from Interacao i
        where i.tipoEvento = :tipo and i.desafioId is not null
        group by i.desafioId
        order by i.desafioId
        """)
    List<ContagemPorDesafio> contarRespostasPorDesafio(@Param("tipo") TipoEvento tipo);

    interface ContagemPorTipo {
        TipoEvento getTipoEvento();

        Long getTotal();
    }

    interface ContagemPorPeriodo {
        Integer getPeriodo();

        Long getTotal();
    }

    interface ContagemPorDesafio {
        String getDesafioId();

        Long getRespostas();

        Long getAcertos();
    }
}
