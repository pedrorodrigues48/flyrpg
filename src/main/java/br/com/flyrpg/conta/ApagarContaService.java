package br.com.flyrpg.conta;

import br.com.flyrpg.conta.dto.OQueSomeDto;
import br.com.flyrpg.conta.dto.OQueSomeDto.MesaComOutros;
import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Apagar a conta sem estragar o jogo dos outros. Fala SQL direto porque mexe em tabelas de vários módulos.
 * O que é da pessoa (personagens, rolagens, chat, agenda) o próprio banco apaga junto com ela: on delete cascade.
 */
@Service
public class ApagarContaService {

    private final ContaService contas;
    private final JdbcClient banco;
    private final ApplicationEventPublisher eventos;

    public ApagarContaService(ContaService contas, JdbcClient banco, ApplicationEventPublisher eventos) {
        this.contas = contas;
        this.banco = banco;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public OQueSomeDto oQueSome(long usuarioId) {
        List<MesaComOutros> mesas = banco.sql("""
                        select c.id, c.nome, (select count(*) from membro_campanha outro
                                               where outro.campanha_id = c.id and outro.usuario_id <> :eu) as jogadores
                          from campanha c join membro_campanha eu on eu.campanha_id = c.id
                         where eu.usuario_id = :eu and eu.papel = 'MESTRE' order by c.nome, c.id
                        """).param("eu", usuarioId)
                .query((linha, n) -> new MesaComOutros(linha.getLong("id"), linha.getString("nome"), linha.getInt("jogadores"))).list();
        return new OQueSomeDto(
                textos("select nome from personagem where dono_id = :eu order by nome, id", usuarioId),
                mesas.stream().filter(m -> m.jogadores() == 0).map(MesaComOutros::nome).toList(),
                mesas.stream().filter(m -> m.jogadores() > 0).toList(),
                textos("""
                        select c.nome from campanha c join membro_campanha eu on eu.campanha_id = c.id
                         where eu.usuario_id = :eu and eu.papel = 'JOGADOR' order by c.nome, c.id
                        """, usuarioId),
                banco.sql("select count(*) from conteudo where dono_id = :eu and apagado_em is null")
                        .param("eu", usuarioId).query(Integer.class).single());
    }

    @Transactional
    public void apagar(long usuarioId, String senha, String endereco) {
        contas.conferirSenha(usuarioId, senha, endereco);
        // Quem mestra para outras pessoas encerra cada mesa na página dela, sabendo o que está fazendo
        List<MesaComOutros> comOutros = oQueSome(usuarioId).mesasComOutros();
        if (!comOutros.isEmpty()) {
            throw new RegraVioladaException(comOutros.stream().map(m -> "Você mestra \"" + m.nome()
                    + "\" com outras pessoas: apague a campanha na página dela antes").toList());
        }
        mudar("delete from campanha where id in (select campanha_id from membro_campanha where usuario_id = :eu and papel = 'MESTRE')", usuarioId);
        mudar("delete from personagem where dono_id = :eu", usuarioId);

        // O que ela criou sai das campanhas e das listas. A ficha de quem já usa continua inteira, sem dizer de quem era
        mudar("delete from conteudo_na_campanha where conteudo_id in (select id from conteudo where dono_id = :eu)", usuarioId);
        mudar("delete from conteudo c where dono_id = :eu and not " + ALGUEM_USA, usuarioId);
        mudar("update conteudo set apagado_em = coalesce(apagado_em, now()) where dono_id = :eu", usuarioId);

        mudar("delete from usuario where id = :eu", usuarioId);
        eventos.publishEvent(new LoginsDerrubados(usuarioId));
    }

    /** Roda depois de apagar os personagens e as mesas da pessoa: o que sobrar é uso dos outros. */
    private static final String ALGUEM_USA = """
            exists (
                select 1 from personagem_dnd5e p where c.codigo in (p.raca, p.antecedente, p.subclasse)
                union all select 1 from classe_do_personagem x where x.subclasse = c.codigo
                union all select 1 from talento_do_personagem x where x.talento = c.codigo
                union all select 1 from magia_do_personagem x where x.magia = c.codigo
                union all select 1 from escolha_do_personagem x where x.opcao = c.codigo or x.caracteristica like '%/' || c.codigo || '%'
                union all select 1 from item_inventario x where c.codigo = any (string_to_array(x.codigo, ':'))
                union all select 1 from bau_item x where c.codigo = any (string_to_array(x.codigo, ':'))
                union all select 1 from loja_item x where c.codigo = any (string_to_array(x.codigo, ':'))
                union all select 1 from encontro_criatura x where x.conteudo_id = c.id
                union all select 1 from combatente x where x.conteudo_id = c.id
                union all select 1 from nivel_desfazivel x where x.antes::text like '%"' || c.codigo || '"%'
                union all select 1 from personagem_op x where x.ficha::text like '%"' || c.codigo || '"%'
                    or x.anteriores::text like '%"' || c.codigo || '"%'
                union all select 1 from conteudo x where x.dados::text like '%"' || c.codigo || '"%'
            )""";

    private List<String> textos(String sql, long usuarioId) {
        return banco.sql(sql).param("eu", usuarioId).query(String.class).list();
    }

    private void mudar(String sql, long usuarioId) {
        banco.sql(sql).param("eu", usuarioId).update();
    }
}
