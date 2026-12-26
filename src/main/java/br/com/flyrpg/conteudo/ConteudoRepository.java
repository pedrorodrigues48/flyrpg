package br.com.flyrpg.conteudo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Toda leitura feita a pedido de alguém passa por uma consulta "visível": do SRD, da própria pessoa,
 * ou aprovado numa campanha dela. Monstro e ameaça de campanha são segredo do mestre: jogador nunca recebe.
 */
public interface ConteudoRepository extends JpaRepository<Conteudo, Long> {

    String VISIVEL = """
             c.apagadoEm is null and (c.origem = br.com.flyrpg.conteudo.Origem.SRD or c.donoId = :usuario or exists (
               select 1 from Liberacao l join Membro m on m.campanhaId = l.campanhaId
                where l.conteudoId = c.id and m.usuarioId = :usuario
                  and l.situacao = br.com.flyrpg.conteudo.Situacao.APROVADO
                  and (c.tipo not in (br.com.flyrpg.conteudo.TipoDeConteudo.MONSTRO, br.com.flyrpg.conteudo.TipoDeConteudo.AMEACA)
                       or m.papel = br.com.flyrpg.campanha.Papel.MESTRE)))
            """;

    @Query("select c from Conteudo c where c.tipo = :tipo and" + VISIVEL + "order by c.nome, c.id")
    List<Conteudo> visiveis(TipoDeConteudo tipo, long usuario);

    /** Vários tipos de uma vez, para montar o livro de uma pessoa. */
    @Query("select c from Conteudo c where c.tipo in :tipos and" + VISIVEL + "order by c.nome, c.id")
    List<Conteudo> visiveis(Collection<TipoDeConteudo> tipos, long usuario);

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

    List<Conteudo> findByTipoInAndCodigoIn(Collection<TipoDeConteudo> tipos, Collection<String> codigos);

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

    /** Um conteúdo que um personagem usa. */
    interface Uso {
        Long getPersonagemId();

        Long getConteudoId();

        /** Se o dono já pediu e falta o mestre responder. */
        boolean isPendente();
    }

    /** Tudo o que estes personagens usam, criado por alguém que não é o mestre e sem a aprovação dele. */
    @Query(nativeQuery = true, value = """
            with usado (personagem_id, tipo, codigo) as (
                select personagem_id, 'RACA', raca from personagem_dnd5e
                union select personagem_id, 'ANTECEDENTE', antecedente from personagem_dnd5e
                union select personagem_id, 'SUBCLASSE', subclasse from personagem_dnd5e
                union select personagem_id, 'SUBCLASSE', subclasse from classe_do_personagem
                union select personagem_id, 'TALENTO', talento from talento_do_personagem
                union select personagem_id, 'MAGIA', magia from magia_do_personagem
                union select personagem_id, 'MAGIA', opcao from escolha_do_personagem
                union select personagem_id, 'ITEM', parte from item_inventario, unnest(string_to_array(codigo, ':')) as parte
                union select personagem_id, 'ORIGEM', ficha->>'origem' from personagem_op
                union select personagem_id, 'TRILHA', ficha->>'trilha' from personagem_op
                union select personagem_id, 'TRILHA', ficha->>'trilhaVersatil' from personagem_op
                union select personagem_id, 'PODER', p->>'codigo' from personagem_op, jsonb_array_elements(ficha->'poderes') as p
                union select personagem_id, 'RITUAL', r from personagem_op, jsonb_array_elements_text(ficha->'rituais') as r
                union select personagem_id, t.tipo, i->>'codigo'
                  from personagem_op, jsonb_array_elements(ficha->'itens') as i, (values ('ARMA'), ('EQUIPAMENTO')) as t (tipo)
            )
            select u.personagem_id as "personagemId", c.id as "conteudoId", l.id is not null as "pendente"
              from usado u join conteudo c on c.tipo = u.tipo and c.codigo = u.codigo
              left join conteudo_na_campanha l on l.conteudo_id = c.id and l.campanha_id = :campanha
             where u.personagem_id in (:personagens) and c.origem = 'USUARIO' and c.dono_id is distinct from :mestre
               and (l.id is null or l.situacao = 'PENDENTE')
             order by c.nome, c.id
            """)
    List<Uso> semAprovacao(long campanha, long mestre, Collection<Long> personagens);

    boolean existsByTipoAndCodigo(TipoDeConteudo tipo, String codigo);
}
