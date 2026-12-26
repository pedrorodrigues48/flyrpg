package br.com.flyrpg.op;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.combate.Combate;
import br.com.flyrpg.combate.CombateService;
import br.com.flyrpg.combate.Combatente;
import br.com.flyrpg.combate.HistoricoDoCombate;
import br.com.flyrpg.combate.HistoricoDoCombate.Linha;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.op.dto.MesaDoOp.AcaoRolada;
import br.com.flyrpg.op.dto.MesaDoOp.DanoAplicado;
import br.com.flyrpg.op.dto.MesaDoOp.PedidoDeAcao;
import br.com.flyrpg.op.dto.MesaDoOp.PedidoDeDanoNoOp;
import br.com.flyrpg.op.dto.MesaDoOp.PresencaRolada;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Ameaca;
import br.com.flyrpg.regras.op.Condicoes;
import br.com.flyrpg.regras.op.DanoNoOp;
import br.com.flyrpg.regras.op.FichaDoAgente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Recursos;
import br.com.flyrpg.regras.op.Teste;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O mestre joga com as ameaças: abre a ficha, rola as ações e o susto, e aplica o dano. Tudo aqui é só dele. */
@Service
public class GolpeDoOpService {

    private final CombateService combates;
    private final HistoricoDoCombate historico;
    private final CampanhaService campanhas;
    private final Ameacas ameacas;
    private final AgenteService agentes;
    private final RolagemService rolagens;

    public GolpeDoOpService(CombateService combates, HistoricoDoCombate historico, CampanhaService campanhas,
                            Ameacas ameacas, AgenteService agentes, RolagemService rolagens) {
        this.combates = combates;
        this.historico = historico;
        this.campanhas = campanhas;
        this.ameacas = ameacas;
        this.agentes = agentes;
        this.rolagens = rolagens;
    }

    /** A ficha da ameaça que está no combate: vale mesmo se ela foi apagada. */
    @Transactional(readOnly = true)
    public Ameaca ameaca(long campanhaId, long combatenteId, long usuarioId) {
        return ameacaDe(noCombate(campanhaId, combatenteId, usuarioId));
    }

    /** @param posicao o lugar da ação na ficha, a partir de 0 */
    @Transactional
    public AcaoRolada rolar(long campanhaId, long combatenteId, int posicao, long usuarioId, PedidoDeAcao pedido) {
        Combatente quem = noCombate(campanhaId, combatenteId, usuarioId);
        List<Ameaca.AcaoDaAmeaca> acoes = ameacaDe(quem).acoes();
        if (posicao < 0 || posicao >= acoes.size()) {
            throw new NaoEncontradoException("Essa ameaça não tem essa ação");
        }
        Ameaca.AcaoDaAmeaca acao = acoes.get(posicao);
        if (acao.ataque() == null && acao.dano() == null) {
            throw new RegraVioladaException(List.of(acao.nome() + " não tem nada para rolar"));
        }
        String titulo = quem.getNome() + ": " + acao.nome();
        boolean secreta = !pedido.naVistaDaMesa();

        RolagemDto d20 = null;
        boolean critico = false;
        if (acao.ataque() != null) {
            Teste teste = acao.ataque().teste(CombateDoOp.condicoes(quem.condicoes()), pedido.dadosAMais());
            d20 = rolagens.rolarNaCampanha(usuarioId, campanhaId, titulo, teste.expressao(), RolagemDoAgenteService.modo(teste), secreta);
            critico = d20.dados().stream().anyMatch(d -> d.faces() == 20 && !d.descartado() && d.valor() >= acao.ataque().margem());
        }
        RolagemDto dano = acao.dano() == null ? null : rolagens.rolarNaCampanha(usuarioId, campanhaId,
                titulo + (critico ? " (dano crítico)" : " (dano)"),
                critico ? soOsDados(acao.dano(), acao.ataque().multiplicador()) : acao.dano(), Modo.NORMAL, secreta);
        return new AcaoRolada(combatenteId, acao.nome(), d20, critico, dano, acao.tipoDeDano());
    }

    /** Regra: no crítico multiplicam os dados, não o bônus. */
    private static String soOsDados(String dano, int vezes) {
        ExpressaoDeDados expressao = ExpressaoDeDados.ler(dano);
        return expressao.vezes(vezes).somando(expressao.bonus() * (1 - vezes)).toString();
    }

    /** O dano na Sanidade cai uma vez, e cada agente do combate que ainda se abala faz a sua Vontade. */
    @Transactional
    public PresencaRolada presenca(long campanhaId, long combatenteId, long usuarioId, PedidoDeAcao pedido) {
        Combatente quem = noCombate(campanhaId, combatenteId, usuarioId);
        Ameaca.Presenca presenca = ameacaDe(quem).presenca();
        if (presenca == null) {
            throw new RegraVioladaException(List.of(quem.getNome() + " não assusta quem a vê"));
        }
        boolean secreta = !pedido.naVistaDaMesa();
        List<PresencaRolada.Abalado> grupo = combates.noCombate(combates.doCampanha(campanhaId)).stream()
                .filter(c -> !c.ehMonstro()).map(c -> combates.personagemSeHouver(c).map(PersonagemOp::de).map(p -> {
                    FichaDoAgente ficha = agentes.calcular(p);
                    if (presenca.nexImune() != null && ficha.nex() >= presenca.nexImune()) {
                        return new PresencaRolada.Abalado(c.getId(), p.getNome(), true, null, true);
                    }
                    Teste vontade = ficha.pericia(Pericia.VONTADE).teste();
                    RolagemDto rolou = rolagens.rolarNaCampanha(usuarioId, campanhaId, p.getNome() + ": Vontade", vontade.expressao(),
                            RolagemDoAgenteService.modo(vontade), secreta);
                    return new PresencaRolada.Abalado(c.getId(), p.getNome(), false, rolou, rolou.total() >= presenca.dt());
                })).flatMap(java.util.Optional::stream).toList();
        RolagemDto dano = grupo.stream().allMatch(PresencaRolada.Abalado::passou) ? null
                : rolagens.rolarNaCampanha(usuarioId, campanhaId, quem.getNome() + ": Sanidade", presenca.dano(), Modo.NORMAL, secreta);
        return new PresencaRolada(combatenteId, quem.getNome(), presenca.dt(), dano, grupo);
    }

    @Transactional
    public DanoAplicado aplicar(long campanhaId, long usuarioId, PedidoDeDanoNoOp pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId, Sistema.OP);
        Combate combate = combates.paraMudar(campanhaId);
        if (pedido.alvos().stream().map(PedidoDeDanoNoOp.Alvo::combatenteId).distinct().count() < pedido.alvos().size()) {
            throw new RegraVioladaException(List.of("O mesmo alvo veio duas vezes"));
        }
        List<DanoNoOp.Parcela> golpe = pedido.danos().stream().map(d -> new DanoNoOp.Parcela(d.valor(), d.tipo())).toList();
        List<DanoAplicado.NoAlvo> alvos = new ArrayList<>();
        List<String> doMestre = new ArrayList<>();
        List<String> daMesa = new ArrayList<>();
        historico.fazer(combate, () -> {
            for (PedidoDeDanoNoOp.Alvo alvo : pedido.alvos()) {
                Combatente c = combates.combatente(combate, alvo.combatenteId());
                DanoAplicado.NoAlvo sofreu = c.ehMonstro() ? naAmeaca(c, alvo.metade(), golpe, doMestre)
                        : noAgente(c, alvo.metade(), golpe, doMestre);
                alvos.add(sofreu);
                daMesa.add(paraAMesa(sofreu));
            }
            return new Linha(String.join(". ", doMestre), String.join(". ", daMesa));
        });
        return new DanoAplicado(combates.avisar(combate, eu), alvos);
    }

    private DanoAplicado.NoAlvo naAmeaca(Combatente c, boolean metade, List<DanoNoOp.Parcela> golpe, List<String> registro) {
        Condicoes condicoes = CombateDoOp.condicoes(c.condicoes());
        List<DanoNoOp.Sofrido> conta = DanoNoOp.naAmeaca(golpe, metade, ameacaDe(c), condicoes);
        int total = conta.stream().mapToInt(DanoNoOp.Sofrido::sofrido).sum();
        boolean estavaDePe = c.getPvAtual() > 0;
        c.definirPv(c.getPvAtual() - total);
        registro.add(c.getNome() + " sofreu " + total + " (PV " + c.getPvAtual() + ")");
        return new DanoAplicado.NoAlvo(c.getId(), c.getNome(), conta, total, 0,
                estavaDePe && c.getPvAtual() == 0 ? "Caiu" : null);
    }

    private DanoAplicado.NoAlvo noAgente(Combatente c, boolean metade, List<DanoNoOp.Parcela> golpe, List<String> registro) {
        PersonagemOp p = PersonagemOp.de(combates.personagem(c));
        List<DanoNoOp.Sofrido> conta = DanoNoOp.noAgente(golpe, metade, agentes.calcular(p).resistenciaADano());
        int noCorpo = conta.stream().filter(d -> !d.naSanidade()).mapToInt(DanoNoOp.Sofrido::sofrido).sum();
        int naMente = conta.stream().filter(DanoNoOp.Sofrido::naSanidade).mapToInt(DanoNoOp.Sofrido::sofrido).sum();
        Recursos antes = p.getFicha().recursos();
        Recursos depois = antes.sofrerDano(noCorpo).perderSanidade(naMente);
        agentes.mudar(p, a -> a.comRecursos(depois));

        List<String> avisos = new ArrayList<>();
        if (depois.morte().ativa() && !antes.morte().ativa()) {
            avisos.add("Morrendo");
        }
        if (depois.loucura().ativa() && !antes.loucura().ativa()) {
            avisos.add("Enlouquecendo");
        }
        List<String> partes = new ArrayList<>();
        if (noCorpo > 0 || naMente == 0) {
            partes.add("sofreu " + noCorpo + " (PV " + depois.pv() + ")");
        }
        if (naMente > 0) {
            partes.add("perdeu " + naMente + " de Sanidade (" + depois.sanidade() + ")");
        }
        registro.add(c.getNome() + " " + String.join(" e ", partes));
        return new DanoAplicado.NoAlvo(c.getId(), c.getNome(), conta, noCorpo, naMente,
                avisos.isEmpty() ? null : String.join(" e ", avisos));
    }

    /** Sem os números: a mesa sabe quem apanhou e quem caiu. */
    private static String paraAMesa(DanoAplicado.NoAlvo sofreu) {
        String oQue = sofreu.pv() > 0 && sofreu.sanidade() > 0 ? " sofreu dano e perdeu Sanidade"
                : sofreu.pv() > 0 ? " sofreu dano" : sofreu.sanidade() > 0 ? " perdeu Sanidade" : " não sofreu dano";
        return sofreu.nome() + oQue + (sofreu.aviso() == null ? "" : ": " + sofreu.aviso().toLowerCase());
    }

    private Combatente noCombate(long campanhaId, long combatenteId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.OP);
        return combates.combatente(combates.doCampanha(campanhaId), combatenteId);
    }

    private Ameaca ameacaDe(Combatente c) {
        if (c.getConteudoId() == null) {
            throw new NaoEncontradoException(c.getNome() + " não é uma ameaça");
        }
        return ameacas.ameaca(c.getConteudoId());
    }
}
