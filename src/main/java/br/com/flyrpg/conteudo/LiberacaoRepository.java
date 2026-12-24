package br.com.flyrpg.conteudo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LiberacaoRepository extends JpaRepository<Liberacao, Long> {

    List<Liberacao> findByConteudoId(long conteudoId);

    Optional<Liberacao> findByConteudoIdAndCampanhaId(long conteudoId, long campanhaId);

    /** Os pedidos primeiro, do mais antigo para o mais novo. O que o dono apagou não aparece. */
    @Query("""
            select l from Liberacao l join Conteudo c on c.id = l.conteudoId
             where l.campanhaId = :campanha and c.apagadoEm is null
             order by case when l.situacao = br.com.flyrpg.conteudo.Situacao.PENDENTE then 0 else 1 end, l.criadoEm, l.id
            """)
    List<Liberacao> daCampanha(long campanha);

    /** Quem sai da campanha leva o que tinha liberado nela. Quem já usa continua usando. */
    @Modifying
    @Query("""
            delete from Liberacao l where l.campanhaId = :campanha
               and l.conteudoId in (select c.id from Conteudo c where c.donoId = :dono)
            """)
    void tirarOsDe(long campanha, long dono);
}
