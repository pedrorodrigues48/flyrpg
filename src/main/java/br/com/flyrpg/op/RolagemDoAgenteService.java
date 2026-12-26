package br.com.flyrpg.op;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.op.dto.PedidosDoAgente.RolagemDeAtaque;
import br.com.flyrpg.op.dto.PedidosDoAgente.RolagemDeAtributo;
import br.com.flyrpg.op.dto.PedidosDoAgente.RolagemDePericia;
import br.com.flyrpg.op.dto.ResultadosDoAgente.AtaqueDoAgenteRolado;
import br.com.flyrpg.op.dto.ResultadosDoAgente.PericiaRolada;
import br.com.flyrpg.op.dto.ResultadosDoAgente.RitualConjurado;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.Atributo;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Condicoes;
import br.com.flyrpg.regras.op.CustoDoRitual;
import br.com.flyrpg.regras.op.FichaDoAgente;
import br.com.flyrpg.regras.op.FichaDoAgente.AtaqueDoAgente;
import br.com.flyrpg.regras.op.FichaDoAgente.PericiaNaFicha;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.Nex;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.Teste;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Rola pela ficha do agente: perícia, ataque com dano e ritual, gastando os PE. */
@Service
public class RolagemDoAgenteService {

    private final AgenteService agentes;
    private final RolagemService rolagens;
    private final Estante estante;

    public RolagemDoAgenteService(AgenteService agentes, RolagemService rolagens, Estante estante) {
        this.agentes = agentes;
        this.rolagens = rolagens;
        this.estante = estante;
    }

    /** O teste só do atributo, sem perícia. */
    @Transactional
    public PericiaRolada atributo(long id, long usuarioId, Atributo atributo, RolagemDeAtributo pedido) {
        PersonagemOp personagem = agentes.doDono(id, usuarioId);
        Teste teste = agentes.calcular(personagem).atributos().get(atributo).com(pedido.dadosAMais(), pedido.bonus());
        return new PericiaRolada(rolagens.rolar(usuarioId, id, atributo.nome(), teste.expressao(), modo(teste)),
                agentes.mostrar(personagem));
    }

    @Transactional
    public PericiaRolada pericia(long id, long usuarioId, Pericia pericia, RolagemDePericia pedido) {
        PersonagemOp personagem = agentes.doDono(id, usuarioId);
        FichaDoAgente ficha = agentes.calcular(personagem);
        PericiaNaFicha naFicha = ficha.pericia(pericia);
        if (!naFicha.podeUsar()) {
            throw erro(pericia.nome() + " só funciona com treino");
        }
        String expressao = naFicha.teste().com(pedido.dadosAMais(), pedido.bonus()).expressao();
        if (pedido.pe() > 0) {
            Agente agente = personagem.getFicha();
            if (agente.classe() != Classe.ESPECIALISTA || !agente.peritas().contains(pericia)) {
                throw erro("O Perito não vale para " + pericia.nome());
            }
            HabilidadeDaClasse.Uso uso = HabilidadeDaClasse.usos(agente.classe(), agente.passo()).stream()
                    .filter(u -> u.pe() == pedido.pe()).findFirst().orElseThrow(() -> erro("O Perito não tem esse custo ainda"));
            gastar(personagem, ficha, uso.pe(), 2, HabilidadeDaClasse.PERITO);
            expressao = ExpressaoDeDados.ler(expressao).mais(ExpressaoDeDados.ler(uso.dado())).toString();
        }
        RolagemDto rolagem = rolagens.rolar(usuarioId, id, pericia.nome(), expressao,
                modo(naFicha.teste().com(pedido.dadosAMais(), pedido.bonus())));
        return new PericiaRolada(rolagem, agentes.mostrar(personagem));
    }

    /** Rola o ataque e o dano. É crítico quando o d20 que valeu alcança a margem da arma. */
    @Transactional
    public AtaqueDoAgenteRolado atacar(long id, long usuarioId, RolagemDeAtaque pedido) {
        PersonagemOp personagem = agentes.doDono(id, usuarioId);
        FichaDoAgente ficha = agentes.calcular(personagem);
        conferirSeAge(personagem);
        if (pedido.ataque() >= ficha.ataques().size()) {
            throw new NaoEncontradoException("Esse ataque não está na ficha");
        }
        AtaqueDoAgente ataque = ficha.ataques().get(pedido.ataque());
        int especial = pedido.especialNoAtaque() + pedido.especialNoDano();
        if (especial > 0) {
            Agente agente = personagem.getFicha();
            if (pedido.especialNoAtaque() % 5 != 0 || pedido.especialNoDano() % 5 != 0) {
                throw erro("O Ataque Especial se divide de 5 em 5");
            }
            HabilidadeDaClasse.Uso uso = agente.classe() != Classe.COMBATENTE ? null
                    : HabilidadeDaClasse.usos(agente.classe(), agente.passo()).stream().filter(u -> u.bonus() == especial)
                            .findFirst().orElse(null);
            if (uso == null) {
                throw erro("O seu Ataque Especial não chega a +" + especial);
            }
            gastar(personagem, ficha, uso.pe(), 2, HabilidadeDaClasse.ATAQUE_ESPECIAL);
        }
        Teste teste = ataque.teste().com(pedido.dadosAMais(), pedido.especialNoAtaque());
        RolagemDto d20 = rolagens.rolar(usuarioId, id, "Ataque: " + ataque.nome(), teste.expressao(), modo(teste));
        int valeu = d20.dados().stream().filter(d -> d.faces() == 20 && !d.descartado()).findFirst().orElseThrow().valor();
        boolean critico = valeu >= ataque.margem();
        RolagemDto dano = rolagens.rolar(usuarioId, id, (critico ? "Dano crítico: " : "Dano: ") + ataque.nome(),
                ExpressaoDeDados.ler(critico ? ataque.danoCritico() : ataque.dano()).somando(pedido.especialNoDano()).toString(),
                Modo.NORMAL);
        return new AtaqueDoAgenteRolado(ataque.nome(), d20, critico, dano, ataque.tipoDeDano(), agentes.mostrar(personagem));
    }

    /** Gasta os PE, testa Ocultismo contra o preço do paranormal e rola o dano, se houver. */
    @Transactional
    public RitualConjurado conjurar(long id, long usuarioId, String codigo, Ritual.Forma forma) {
        PersonagemOp personagem = agentes.doDono(id, usuarioId);
        FichaDoAgente ficha = agentes.calcular(personagem);
        conferirSeAge(personagem);
        Agente agente = personagem.getFicha();
        Ritual ritual = agente.rituais().contains(codigo) ? estante.emUso(personagem).ritual(codigo).orElse(null) : null;
        if (ritual == null) {
            throw new NaoEncontradoException("O agente não conhece esse ritual");
        }
        Map<Ritual.Forma, Integer> custos = CustoDoRitual.formas(ritual, agente);
        Integer custo = custos.get(forma);
        if (custo == null) {
            throw erro(ritual.nome() + " não tem essa forma");
        }
        // O Alquebrado já está no custo
        cobrar(personagem, ficha, custo, custos.get(Ritual.Forma.PADRAO), ritual.nome());

        Teste teste = ficha.pericia(Pericia.OCULTISMO).teste();
        int dt = Ritual.dtDoPreco(custo);
        RolagemDto ocultismo = rolagens.rolar(usuarioId, id, "Ocultismo: " + ritual.nome(), teste.expressao(), modo(teste));
        boolean passou = ocultismo.total() >= dt;
        int perdida = ritual.sanidadePerdida(custo, passou);
        if (perdida > 0) {
            personagem.mudar(personagem.getFicha().comRecursos(personagem.getFicha().recursos().perderSanidade(perdida)));
        }
        // O dano que o catálogo sabe é o da forma padrão; o das outras está na descrição
        RolagemDto dano = ritual.dano() == null || forma != Ritual.Forma.PADRAO ? null
                : rolagens.rolar(usuarioId, id, "Dano: " + ritual.nome(), ritual.dano().dados(), Modo.NORMAL);
        return new RitualConjurado(ritual.nome(), custo, ocultismo, dt, passou, perdida, dano,
                dano == null ? null : ritual.dano().tipo(), agentes.mostrar(personagem));
    }

    private static void gastar(PersonagemOp personagem, FichaDoAgente ficha, int pe, int minimo, String oQue) {
        int aMais = new Condicoes(personagem.getFicha().condicoes()).peAMais();
        cobrar(personagem, ficha, pe + aMais, minimo + aMais, oQue);
    }

    private static void cobrar(PersonagemOp personagem, FichaDoAgente ficha, int pe, int minimo, String oQue) {
        if (!Nex.podeGastar(pe, minimo, ficha.limiteDePe())) {
            throw erro(oQue + " custa " + pe + " PE, e o seu limite por turno é " + ficha.limiteDePe());
        }
        personagem.mudar(personagem.getFicha().comRecursos(personagem.getFicha().recursos().gastarPe(pe)));
    }

    private static void conferirSeAge(PersonagemOp personagem) {
        if (new Condicoes(personagem.getFicha().condicoes()).naoAge()) {
            throw erro("Nesta condição o agente não age");
        }
    }

    static Modo modo(Teste teste) {
        return teste.ficaOMenor() ? Modo.FICA_O_MENOR : Modo.FICA_O_MAIOR;
    }

    private static RegraVioladaException erro(String motivo) {
        return new RegraVioladaException(List.of(motivo));
    }
}
