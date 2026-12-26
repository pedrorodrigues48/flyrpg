package br.com.flyrpg.op;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.conteudo.LiberacaoService;
import br.com.flyrpg.conteudo.dto.SemAprovacaoDto;
import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.MesaDoOp.LinhaDoEscudo;
import br.com.flyrpg.op.dto.MesaDoOp.PedidoDeRecompensaDoOp;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.Personagens;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.FichaDoAgente;
import br.com.flyrpg.regras.op.Nex;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Recursos;
import br.com.flyrpg.sistema.SistemaDeRpg;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O Escudo do Mestre, a ficha dos jogadores em leitura e as recompensas. Tudo aqui é só do mestre. */
@Service
public class MesaDoOpService {

    private final CampanhaService campanhas;
    private final UsuarioRepository usuarios;
    private final Personagens personagens;
    private final AgenteService agentes;
    private final OpNoPortal portal;
    private final LiberacaoService liberacoes;
    private final ApplicationEventPublisher eventos;

    public MesaDoOpService(CampanhaService campanhas, UsuarioRepository usuarios, Personagens personagens,
                           AgenteService agentes, OpNoPortal portal, LiberacaoService liberacoes,
                           ApplicationEventPublisher eventos) {
        this.campanhas = campanhas;
        this.usuarios = usuarios;
        this.personagens = personagens;
        this.agentes = agentes;
        this.portal = portal;
        this.liberacoes = liberacoes;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<LinhaDoEscudo> escudo(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.OP);
        List<Membro> jogando = campanhas.membrosDaMesa(campanhaId).stream().filter(m -> m.getPersonagemId() != null).toList();
        List<Long> ids = jogando.stream().map(Membro::getPersonagemId).toList();
        Map<Long, PersonagemOp> porId = personagens.porIds(ids).stream().map(PersonagemOp::de)
                .collect(Collectors.toMap(Personagem::getId, Function.identity()));
        Map<Long, String> nomes = usuarios.findAllById(jogando.stream().map(Membro::getUsuarioId).toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
        Map<Long, List<SemAprovacaoDto>> semAprovacao = liberacoes.semAprovacao(campanhaId, usuarioId, ids);
        return jogando.stream().filter(m -> porId.containsKey(m.getPersonagemId()))
                .map(m -> linha(m, porId.get(m.getPersonagemId()), nomes.get(m.getUsuarioId()),
                        semAprovacao.getOrDefault(m.getPersonagemId(), List.of()))).toList();
    }

    private LinhaDoEscudo linha(Membro membro, PersonagemOp p, String jogador, List<SemAprovacaoDto> semAprovacao) {
        Agente a = p.getFicha();
        FichaDoAgente ficha = agentes.calcular(p);
        Recursos r = a.recursos();
        Recursos.Maximos max = ficha.maximos();
        return new LinhaDoEscudo(membro.getId(), jogador, p.getId(), p.getNome(), a.classe().nome(), a.classe().name(),
                ficha.nex(), a.nexLiberado(), a.nexLiberadoAte(), r.pv(), max.pv(), r.pvTemporarios(),
                FaixaDePv.de(r.pv(), max.pv(), r.morte().perdido()), r.sanidade(), max.sanidade(), r.pe(), max.pe(),
                ficha.limiteDePe(), ficha.defesa(), ficha.esquiva(), ficha.bloqueio(), ficha.pericia(Pericia.INICIATIVA).teste(),
                ficha.pericia(Pericia.PERCEPCAO).teste(), ficha.pericia(Pericia.VONTADE).teste(), ficha.deslocamento(),
                a.prestigio(), ficha.patente().nome(),
                portal.condicoes(p).stream().map(SistemaDeRpg.CondicaoMarcada::nome).toList(), semAprovacao);
    }

    /** A ficha de quem joga na campanha, para o mestre só olhar. */
    @Transactional(readOnly = true)
    public AgenteDto agenteDe(long campanhaId, long usuarioId, long membroId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.OP);
        Long id = campanhas.membrosDaMesa(campanhaId).stream().filter(m -> m.getId() == membroId)
                .map(Membro::getPersonagemId).filter(Objects::nonNull).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não tem agente nesta campanha"));
        return agentes.mostrar(PersonagemOp.de(personagens.porIds(List.of(id)).getFirst()));
    }

    /** O NEX fica liberado para cada um escolher o que ganha; o prestígio já soma. */
    @Transactional
    public List<LinhaDoEscudo> recompensar(long campanhaId, long usuarioId, PedidoDeRecompensaDoOp pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.OP);
        if (pedido.passos() == 0 && pedido.prestigio() == 0) {
            throw new RegraVioladaException(List.of("Escolha quanto NEX ou prestígio dar"));
        }
        Map<Long, Long> porMembro = campanhas.membrosDaMesa(campanhaId).stream().filter(m -> m.getPersonagemId() != null)
                .collect(Collectors.toMap(Membro::getId, Membro::getPersonagemId));
        if (!porMembro.keySet().containsAll(pedido.membros())) {
            throw new RegraVioladaException(List.of("Um dos escolhidos não tem agente nesta campanha"));
        }
        for (Personagem quem : personagens.paraMudar(pedido.membros().stream().distinct().map(porMembro::get).toList())) {
            PersonagemOp p = PersonagemOp.de(quem);
            if (pedido.passos() > 0 && p.getFicha().passo() + p.getFicha().nexLiberado() >= Nex.ULTIMO_PASSO) {
                throw new RegraVioladaException(List.of(p.getNome() + " já está no NEX 99%, ou tem NEX liberado até lá"));
            }
            agentes.mudar(p, a -> a.comNexLiberado(a.nexLiberado() + pedido.passos())
                    .comPrestigio(Math.max(0, Math.min(9999, a.prestigio() + pedido.prestigio()))));
        }
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "ficha"));
        return escudo(campanhaId, usuarioId);
    }
}
