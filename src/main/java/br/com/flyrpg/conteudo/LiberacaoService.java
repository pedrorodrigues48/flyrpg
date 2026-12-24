package br.com.flyrpg.conteudo;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Papel;
import br.com.flyrpg.campanha.dto.ResumoDeCampanhaDto;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.conteudo.dto.CampanhaDoConteudoDto;
import br.com.flyrpg.conteudo.dto.ConteudoDaCampanhaDto;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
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

    public LiberacaoService(LiberacaoRepository liberacoes, ConteudoRepository conteudos, ConteudoService conteudo,
                            CampanhaService campanhas, UsuarioRepository usuarios) {
        this.liberacoes = liberacoes;
        this.conteudos = conteudos;
        this.conteudo = conteudo;
        this.campanhas = campanhas;
        this.usuarios = usuarios;
    }

    /** As campanhas do dono, com a situação do conteúdo em cada uma. */
    @Transactional(readOnly = true)
    public List<CampanhaDoConteudoDto> campanhasDe(long conteudoId, long usuarioId) {
        conteudo.doDono(conteudoId, usuarioId);
        Map<Long, Situacao> situacoes = liberacoes.findByConteudoId(conteudoId).stream()
                .collect(Collectors.toMap(Liberacao::getCampanhaId, Liberacao::getSituacao));
        return campanhas.minhas(usuarioId).stream().map(c -> mostrar(c, situacoes.get(c.id()))).toList();
    }

    /** O dono pede; se ele é o mestre, já fica aprovado. Pedir de novo não muda nada. */
    @Transactional
    public List<CampanhaDoConteudoDto> pedir(long conteudoId, long campanhaId, long usuarioId) {
        conteudo.doDono(conteudoId, usuarioId);
        boolean mestre = campanhas.membroDe(campanhaId, usuarioId).ehMestre();
        Liberacao liberacao = liberacoes.findByConteudoIdAndCampanhaId(conteudoId, campanhaId)
                .orElseGet(() -> liberacoes.save(new Liberacao(conteudoId, campanhaId, Situacao.PENDENTE)));
        if (mestre) {
            liberacao.aprovar();
        }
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
        return daCampanha.stream().map(l -> porId.get(l.getConteudoId())).map(c -> new ConteudoDaCampanhaDto(
                conteudo.mostrar(c, mestreId), donos.get(c.getDonoId()), situacaoDe(daCampanha, c))).toList();
    }

    @Transactional
    public List<ConteudoDaCampanhaDto> aprovar(long campanhaId, long conteudoId, long mestreId) {
        campanhas.doMestre(campanhaId, mestreId);
        naCampanha(campanhaId, conteudoId).aprovar();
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

    private static Situacao situacaoDe(List<Liberacao> liberacoes, Conteudo c) {
        return liberacoes.stream().filter(l -> l.getConteudoId() == c.getId()).findFirst().orElseThrow().getSituacao();
    }

    private static CampanhaDoConteudoDto mostrar(ResumoDeCampanhaDto campanha, Situacao situacao) {
        return new CampanhaDoConteudoDto(campanha.id(), campanha.nome(),
                campanha.meuPapel() == Papel.MESTRE, situacao);
    }
}
