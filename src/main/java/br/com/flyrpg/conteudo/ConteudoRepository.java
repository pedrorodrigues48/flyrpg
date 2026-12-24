package br.com.flyrpg.conteudo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Toda leitura feita a pedido de alguém passa por uma consulta "visível": do SRD, da própria pessoa,
 * ou aprovado numa campanha dela. Monstro de campanha é segredo do mestre: jogador nunca recebe.
 */
public interface ConteudoRepository extends JpaRepository<Conteudo, Long> {

    String VISIVEL = """
             c.apagadoEm is null and (c.origem = br.com.flyrpg.conteudo.Origem.SRD or c.donoId = :usuario or exists (
               select 1 from Liberacao l join Membro m on m.campanhaId = l.campanhaId
                where l.conteudoId = c.id and m.usuarioId = :usuario
                  and l.situacao = br.com.flyrpg.conteudo.Situacao.APROVADO
                  and (c.tipo <> br.com.flyrpg.conteudo.TipoDeConteudo.MONSTRO
                       or m.papel = br.com.flyrpg.campanha.Papel.MESTRE)))
            """;

    @Query("select c from Conteudo c where c.tipo = :tipo and" + VISIVEL + "order by c.nome, c.id")
    List<Conteudo> visiveis(TipoDeConteudo tipo, long usuario);

    @Query("select c from Conteudo c where c.id = :id and" + VISIVEL)
    Optional<Conteudo> visivel(long id, long usuario);

    @Query("select c from Conteudo c where c.tipo = :tipo and c.codigo = :codigo and" + VISIVEL)
    Optional<Conteudo> visivelPorCodigo(TipoDeConteudo tipo, String codigo, long usuario);

    @Query("select c from Conteudo c where c.tipo = :tipo and c.codigo in :codigos and" + VISIVEL)
    List<Conteudo> visiveisPorCodigo(TipoDeConteudo tipo, Collection<String> codigos, long usuario);

    @Query("select c from Conteudo c where c.tipo = :tipo and c.donoId = :dono and c.apagadoEm is null order by c.nome, c.id")
    List<Conteudo> meus(TipoDeConteudo tipo, long dono);

    /** Para o que alguém já usa: vale mesmo apagado ou fora da campanha. Só com códigos que vieram do banco. */
    List<Conteudo> findByTipoAndCodigoIn(TipoDeConteudo tipo, Collection<String> codigos);

    /** O SRD é público: serve até para quem não entrou. */
    @Query("select c from Conteudo c where c.tipo = :tipo and c.origem = br.com.flyrpg.conteudo.Origem.SRD order by c.nome, c.id")
    List<Conteudo> doSrd(TipoDeConteudo tipo);

    @Query("select c from Conteudo c where c.tipo = :tipo and c.codigo = :codigo and c.origem = br.com.flyrpg.conteudo.Origem.SRD")
    Optional<Conteudo> doSrd(TipoDeConteudo tipo, String codigo);

    String NA_MAO_DO_MESTRE = """
             c.tipo = :tipo and c.apagadoEm is null and (c.donoId = :mestre or exists (
               select 1 from Liberacao l where l.conteudoId = c.id and l.campanhaId = :campanha
                  and l.situacao = br.com.flyrpg.conteudo.Situacao.APROVADO))
            """;

    @Query("select c from Conteudo c where" + NA_MAO_DO_MESTRE + "order by c.nome, c.id")
    List<Conteudo> naMaoDoMestre(long campanha, long mestre, TipoDeConteudo tipo);

    @Query("select c from Conteudo c where c.id = :id and" + NA_MAO_DO_MESTRE)
    Optional<Conteudo> naMaoDoMestre(long campanha, long mestre, TipoDeConteudo tipo, long id);

    boolean existsByTipoAndCodigo(TipoDeConteudo tipo, String codigo);
}
