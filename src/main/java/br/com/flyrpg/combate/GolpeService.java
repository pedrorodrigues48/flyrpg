package br.com.flyrpg.combate;

import br.com.flyrpg.bestiario.BestiarioService;
import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.combate.HistoricoDoCombate.Linha;
import br.com.flyrpg.combate.dto.DanoAplicadoDto.ConcentracaoDoMonstro;
import br.com.flyrpg.combate.dto.DanoAplicadoDto;
import br.com.flyrpg.combate.dto.HabilidadeRoladaDto.DanoRolado;
import br.com.flyrpg.combate.dto.HabilidadeRoladaDto;
import br.com.flyrpg.combate.dto.PedidoDeDano;
import br.com.flyrpg.combate.dto.PedidoDeHabilidade;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.condicao.EstadoService;
import br.com.flyrpg.condicao.dto.DanoDto;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Concentracao;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.DanoNoAlvo.Aplicada;
import br.com.flyrpg.regras.dnd5e.DanoNoAlvo;
import br.com.flyrpg.regras.dnd5e.Defesa;
import br.com.flyrpg.regras.dnd5e.Habilidade;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import br.com.flyrpg.regras.Sistema;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O mestre joga com os monstros: abre a ficha, rola as ações e aplica o dano nos alvos. Tudo aqui é só dele. */
@Service
public class GolpeService {

    private final CombateService combates;
    private final CampanhaService campanhas;
    private final BestiarioService bestiario;
    private final PersonagemService personagens;
    private final EstadoService estados;
    private final RolagemService rolagens;
    private final HistoricoDoCombate historico;

    public GolpeService(CombateService combates, CampanhaService campanhas, BestiarioService bestiario,
                        PersonagemService personagens, EstadoService estados, RolagemService rolagens,
                        HistoricoDoCombate historico) {
        this.historico = historico;
        this.combates = combates;
        this.campanhas = campanhas;
        this.bestiario = bestiario;
        this.personagens = personagens;
        this.estados = estados;
        this.rolagens = rolagens;
    }

    /** A ficha do monstro que está no combate: vale mesmo se ele foi apagado do bestiário. */
    @Transactional(readOnly = true)
    public MonstroDto monstro(long campanhaId, long combatenteId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        return monstroDe(combates.combatente(combates.doCampanha(campanhaId), combatenteId));
    }

    /** @param posicao o lugar da habilidade na ficha, a partir de 0 */
    @Transactional
    public HabilidadeRoladaDto rolar(long campanhaId, long combatenteId, int posicao, long usuarioId,
                                     PedidoDeHabilidade pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        Combatente quem = combates.combatente(combates.doCampanha(campanhaId), combatenteId);
        List<Habilidade> habilidades = monstroDe(quem).habilidades();
        if (posicao < 0 || posicao >= habilidades.size()) {
            throw new NaoEncontradoException("Esse monstro não tem essa ação");
        }
        Habilidade habilidade = habilidades.get(posicao);
        if (habilidade.ataque() == null && habilidade.danos().isEmpty()) {
            throw new RegraVioladaException(List.of(habilidade.nome() + " não tem nada para rolar"));
        }
        String titulo = quem.getNome() + ": " + habilidade.nome();

        RolagemDto ataque = null;
        if (habilidade.ataque() != null) {
            ataque = rolagens.rolarNaCampanha(usuarioId, campanhaId, titulo, Dano.somar("1d20", habilidade.ataque()),
                    modo(CombateDoDnd5e.condicoes(quem.condicoes()), pedido.modo()), !pedido.naVistaDaMesa());
        }
        boolean critico = ataque != null && ataque.vinteNatural();
        boolean errou = ataque != null && ataque.umNatural(); // Regra: 1 natural erra sempre
        List<DanoRolado> danos = new ArrayList<>();
        for (Habilidade.DanoDaHabilidade dano : errou ? List.<Habilidade.DanoDaHabilidade>of() : habilidade.danos()) {
            String expressao = dano.expressao(critico);
            RolagemDto rolado = Dano.fixo(expressao) ? null : rolagens.rolarNaCampanha(usuarioId, campanhaId,
                    titulo + (critico ? " (dano crítico)" : " (dano)"), expressao, Modo.NORMAL, !pedido.naVistaDaMesa());
            int valor = Math.max(0, rolado == null ? Integer.parseInt(expressao) : rolado.total());
            danos.add(new DanoRolado(dano.tipo(), dano.quando(), expressao, valor, rolado));
        }
        return new HabilidadeRoladaDto(combatenteId, habilidade.nome(), ataque, critico, errou,
                habilidade.salvaguarda(), danos);
    }

    @Transactional
    public DanoAplicadoDto aplicar(long campanhaId, long usuarioId, PedidoDeDano pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        Combate combate = combates.paraMudar(campanhaId);
        if (pedido.alvos().stream().map(PedidoDeDano.Alvo::combatenteId).distinct().count() < pedido.alvos().size()) {
            throw new RegraVioladaException(List.of("O mesmo alvo veio duas vezes"));
        }
        List<DanoNoAlvo.Parcela> parcelas = pedido.danos().stream()
                .map(d -> new DanoNoAlvo.Parcela(d.metade() ? d.valor() / 2 : d.valor(), d.tipo())).toList();
        List<DanoAplicadoDto.NoAlvo> alvos = new ArrayList<>();
        List<String> doMestre = new ArrayList<>();
        List<String> daMesa = new ArrayList<>();
        historico.fazer(combate, () -> {
            for (PedidoDeDano.Alvo alvo : pedido.alvos()) {
                Combatente c = combates.combatente(combate, alvo.combatenteId());
                DanoAplicadoDto.NoAlvo sofreu = aplicar(c, alvo, parcelas, pedido);
                alvos.add(sofreu);
                doMestre.add(paraOMestre(c, sofreu));
                daMesa.add(paraAMesa(c, sofreu));
            }
            return new Linha(String.join(". ", doMestre), String.join(". ", daMesa));
        });
        return new DanoAplicadoDto(combates.avisar(combate, eu), alvos);
    }

    private DanoAplicadoDto.NoAlvo aplicar(Combatente c, PedidoDeDano.Alvo alvo, List<DanoNoAlvo.Parcela> parcelas, PedidoDeDano pedido) {
        List<Aplicada> conta = DanoNoAlvo.calcular(parcelas, alvo.metade(), defesas(c, alvo.ajuste()), pedido.golpe());
        int total = conta.stream().mapToInt(Aplicada::sofrido).sum();
        if (!c.ehMonstro()) {
            DanoDto dano = estados.sofrerDanoNaMesa(personagem(c), total, pedido.critico());
            return new DanoAplicadoDto.NoAlvo(c.getId(), c.getNome(), conta, total, dano.salvaguardaDeConcentracao(),
                    dano.concentracaoEncerrada() == null ? null : dano.concentracaoEncerrada().nome(), null);
        }
        String mantinha = c.getConcentracao();
        c.definirPv(c.getPvAtual() - total);
        boolean caiu = mantinha != null && c.getConcentracao() == null;
        return new DanoAplicadoDto.NoAlvo(c.getId(), c.getNome(), conta, total, null, caiu ? mantinha : null,
                mantinha == null || caiu || total == 0 ? null : new ConcentracaoDoMonstro(mantinha, Concentracao.cdAoSofrer(total)));
    }

    private String paraOMestre(Combatente c, DanoAplicadoDto.NoAlvo sofreu) {
        int pv = c.ehMonstro() ? c.getPvAtual() : personagem(c).getPontosDeVida().atual();
        return c.getNome() + " sofreu " + sofreu.total() + " (PV " + pv + ")" + concentracao(sofreu);
    }

    /** Sem os números: a mesa sabe quem apanhou e quem caiu, como já vê pela faixa de PV. */
    private String paraAMesa(Combatente c, DanoAplicadoDto.NoAlvo sofreu) {
        if (sofreu.total() == 0) {
            return c.getNome() + " não sofreu dano";
        }
        boolean caiu = c.ehMonstro() ? c.getPvAtual() == 0 : personagem(c).getPontosDeVida().atual() == 0;
        return c.getNome() + (caiu ? " sofreu dano e caiu" : " sofreu dano") + (c.ehMonstro() ? "" : concentracao(sofreu));
    }

    private static String concentracao(DanoAplicadoDto.NoAlvo sofreu) {
        return sofreu.concentracaoEncerrada() == null && sofreu.salvaguardaDeConcentracao() != null ? ". Manteve a concentração"
                : CombateService.semMagia(sofreu.concentracaoEncerrada());
    }

    private List<Defesa> defesas(Combatente c, Defesa.Tipo ajuste) {
        List<Defesa> defesas = new ArrayList<>();
        if (c.getConteudoId() != null) {
            defesas.addAll(bestiario.monstroEmUso(c.getConteudoId()).defesas());
        }
        Condicoes condicoes = c.ehMonstro() ? CombateDoDnd5e.condicoes(c.condicoes()) : personagem(c).getCondicoes();
        if (condicoes.tem(Condicao.PETRIFICADO)) { // Regra: petrificado resiste a todo dano
            defesas.add(Defesa.contraTudo(Defesa.Tipo.RESISTENTE));
        }
        if (!c.ehMonstro()) {
            Set<TipoDeDano> daFicha = personagens.calcularFicha(personagem(c)).resistencias();
            if (!daFicha.isEmpty()) { // um anel, a Fúria...
                defesas.add(new Defesa(Defesa.Tipo.RESISTENTE, daFicha, Defesa.Quando.SEMPRE));
            }
        }
        if (ajuste != null) {
            defesas.add(Defesa.contraTudo(ajuste));
        }
        return defesas;
    }

    private PersonagemDnd5e personagem(Combatente c) {
        return PersonagemDnd5e.de(combates.personagem(c));
    }

    private MonstroDto monstroDe(Combatente c) {
        if (c.getConteudoId() == null) {
            throw new NaoEncontradoException(c.ehMonstro()
                    ? "Este combate começou antes de o rastreador guardar a ficha dos monstros"
                    : c.getNome() + " não é um monstro");
        }
        return bestiario.monstroEmUso(c.getConteudoId());
    }

    private static Modo modo(Condicoes condicoes, Modo pedido) {
        return Condicoes.combinar(condicoes.vantagemNoAtaque() || pedido == Modo.VANTAGEM,
                condicoes.desvantagemNoAtaque() || pedido == Modo.DESVANTAGEM);
    }
}
