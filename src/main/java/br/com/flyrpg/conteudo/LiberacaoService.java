package br.com.flyrpg.conteudo;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Papel;
import br.com.flyrpg.campanha.dto.ResumoDeCampanhaDto;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.conteudo.dto.CampanhaDoConteudoDto;
import br.com.flyrpg.conteudo.dto.ConteudoDaCampanhaDto;
import br.com.flyrpg.conteudo.dto.SemAprovacaoDto;
import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Liberar um conteúdo para uma campanha: o dono pede, o mestre aprova, e só então a mesa vê.
 * O dono sempre pode usar o que é dele; aprovar decide o que os outros veem.
 */
@Service
public class LiberacaoService {

    private final LiberacaoRepository liberacoes;
    private final ConteudoRepository conteudos;
    private final ConteudoService conteudo;
    private final CampanhaService campanhas;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public LiberacaoService(LiberacaoRepository liberacoes, ConteudoRepository conteudos, ConteudoService conteudo,
                            CampanhaService campanhas, UsuarioRepository usuarios, ApplicationEventPublisher eventos) {
        this.liberacoes = liberacoes;
        this.conteudos = conteudos;
        this.conteudo = conteudo;
        this.campanhas = campanhas;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    /** As campanhas do dono, com a situação do conteúdo em cada uma. */
    @Transactional(readOnly = true)
    public List<CampanhaDoConteudoDto> campanhasDe(long conteudoId, long usuarioId) {
        Conteudo meu = conteudo.doDono(conteudoId, usuarioId);
        Map<Long, Situacao> situacoes = liberacoes.findByConteudoId(conteudoId).stream()
                .collect(Collectors.toMap(Liberacao::getCampanhaId, Liberacao::getSituacao));
        return campanhas.minhas(usuarioId).stream().filter(c -> c.sistema() == meu.getSistema()).map(c -> mostrar(c, situacoes.get(c.id()))).toList();
    }

    /** O dono pede; se ele é o mestre, já fica aprovado. Pedir de novo não muda nada. */
    @Transactional
    public List<CampanhaDoConteudoDto> pedir(long conteudoId, long campanhaId, long usuarioId) {
        Conteudo meu = conteudo.doDono(conteudoId, usuarioId);
        boolean mestre = campanhas.membroDe(campanhaId, usuarioId).ehMestre();
        if (campanhas.sistemaDa(campanhaId) != meu.getSistema()) {
            throw new RegraVioladaException(List.of("Essa campanha é de outro sistema"));
        }
        Liberacao liberacao = liberacoes.findByConteudoIdAndCampanhaId(conteudoId, campanhaId)
                .orElseGet(() -> liberacoes.save(new Liberacao(conteudoId, campanhaId)));
        if (mestre) {
            liberacao.aprovar(meu);
        }
        avisarOMestre(campanhaId);
        return campanhasDe(conteudoId, usuarioId);
    }

    /** O dono desiste do pedido ou tira da campanha. */
    @Transactional
    public List<CampanhaDoConteudoDto> retirar(long conteudoId, long campanhaId, long usuarioId) {
        conteudo.doDono(conteudoId, usuarioId);
        liberacoes.findByConteudoIdAndCampanhaId(conteudoId, campanhaId).ifPresent(liberacoes::delete);
        return campanhasDe(conteudoId, usuarioId);
    }

    // ---------- Do mestre ----------

    @Transactional(readOnly = true)
    public List<ConteudoDaCampanhaDto> daCampanha(long campanhaId, long mestreId) {
        campanhas.doMestre(campanhaId, mestreId);
        List<Liberacao> daCampanha = liberacoes.daCampanha(campanhaId);
        Map<Long, Conteudo> porId = conteudos.findAllById(daCampanha.stream().map(Liberacao::getConteudoId).toList())
                .stream().collect(Collectors.toMap(Conteudo::getId, Function.identity()));
        Map<Long, String> donos = usuarios.findAllById(porId.values().stream().map(Conteudo::getDonoId).distinct().toList())
                .stream().collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
        return daCampanha.stream().map(l -> {
            Conteudo c = porId.get(l.getConteudoId());
            return new ConteudoDaCampanhaDto(conteudo.mostrar(c, mestreId), donos.get(c.getDonoId()), l.getSituacao(),
                    mudancas(l, c, mestreId));
        }).toList();
    }

    /** O que o dono mudou depois da aprovação. O que é do próprio mestre não precisa de aviso. */
    private static List<Mudancas.Mudanca> mudancas(Liberacao liberacao, Conteudo c, long mestreId) {
        return liberacao.getAprovadoComo() == null || c.ehDe(mestreId) ? List.of()
                : Mudancas.entre(liberacao.getAprovadoComo().campos(), RetratoDoConteudo.de(c).campos());
    }

    private void avisarOMestre(long campanhaId) {
        eventos.publishEvent(new EventoDaMesa(campanhaId, "conteudo", true, null));
    }

    /**
     * O que cada personagem usa e foi criado por alguém, mas não está aprovado nesta campanha.
     * É só para o mestre saber: o jogador usa o que é dele do mesmo jeito.
     */
    @Transactional(readOnly = true)
    public Map<Long, List<SemAprovacaoDto>> semAprovacao(long campanhaId, long mestreId, List<Long> personagens) {
        if (personagens.isEmpty()) {
            return Map.of();
        }
        List<ConteudoRepository.Uso> usos = conteudos.semAprovacao(campanhaId, mestreId, personagens);
        Map<Long, Conteudo> porId = conteudos.findAllById(usos.stream().map(ConteudoRepository.Uso::getConteudoId).distinct().toList())
                .stream().filter(LiberacaoService::fazAlgo).collect(Collectors.toMap(Conteudo::getId, Function.identity()));
        return usos.stream().filter(u -> porId.containsKey(u.getConteudoId())).collect(Collectors.groupingBy(
                ConteudoRepository.Uso::getPersonagemId, Collectors.mapping(u -> {
                    Conteudo c = porId.get(u.getConteudoId());
                    return new SemAprovacaoDto(c.getTipo(), c.getNome(), u.isPendente());
                }, Collectors.toList())));
    }

    /** Uma carta ou um mapa que o jogador anotou não muda nada no jogo: o mestre não precisa saber. */
    private static boolean fazAlgo(Conteudo c) {
        return c.getTipo() != TipoDeConteudo.ITEM || !c.getEfeitos().isEmpty()
                || Stream.of("arma", "armadura", "magico").anyMatch(parte -> c.getDados().get(parte) != null);
    }

    /** Aprova um pedido, ou aceita o que mudou no que já estava aprovado. */
    @Transactional
    public List<ConteudoDaCampanhaDto> aprovar(long campanhaId, long conteudoId, long mestreId) {
        campanhas.doMestre(campanhaId, mestreId);
        naCampanha(campanhaId, conteudoId).aprovar(conteudos.findById(conteudoId).orElseThrow());
        return daCampanha(campanhaId, mestreId);
    }

    /** Recusa um pedido ou tira o que já estava na mesa. O conteúdo continua com o dono e com quem já usa. */
    @Transactional
    public List<ConteudoDaCampanhaDto> tirar(long campanhaId, long conteudoId, long mestreId) {
        campanhas.doMestre(campanhaId, mestreId);
        liberacoes.delete(naCampanha(campanhaId, conteudoId));
        return daCampanha(campanhaId, mestreId);
    }

    private Liberacao naCampanha(long campanhaId, long conteudoId) {
        return liberacoes.findByConteudoIdAndCampanhaId(conteudoId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Esse conteúdo não está na campanha"));
    }

    private static CampanhaDoConteudoDto mostrar(ResumoDeCampanhaDto campanha, Situacao situacao) {
        return new CampanhaDoConteudoDto(campanha.id(), campanha.nome(),
                campanha.meuPapel() == Papel.MESTRE, situacao);
    }
}
