package br.com.flyrpg.op;

import br.com.flyrpg.combate.Combatente;
import br.com.flyrpg.combate.RegrasDoCombate;
import br.com.flyrpg.combate.dto.PedidoDeIniciativa;
import br.com.flyrpg.dados.Rolador;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.Beira;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.Condicoes;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Recursos;
import br.com.flyrpg.regras.op.Teste;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** O combate com as regras do OP. */
@Component
class CombateDoOp implements RegrasDoCombate {

    /** O que um combate muda num agente. */
    private record Retrato(Recursos recursos, Set<Condicao> condicoes) {

        static Retrato de(Agente a) {
            return new Retrato(a.recursos(), a.condicoes());
        }
    }

    private final AgenteService agentes;
    private final Ameacas ameacas;
    private final RolagemService rolagens;
    private final Rolador rolador;
    private final JsonMapper json;

    CombateDoOp(AgenteService agentes, Ameacas ameacas, RolagemService rolagens, Rolador rolador, JsonMapper json) {
        this.agentes = agentes;
        this.ameacas = ameacas;
        this.rolagens = rolagens;
        this.rolador = rolador;
        this.json = json;
    }

    @Override
    public Sistema sistema() {
        return Sistema.OP;
    }

    @Override
    public String nomeDaCondicao(String codigo) {
        return condicao(codigo).nome();
    }

    @Override
    public Set<String> receber(Set<String> atuais, String nova) {
        return codigos(condicoes(atuais).aplicar(condicao(nova)));
    }

    /** Receber de novo uma que piora troca pela pior. */
    @Override
    public String vira(Set<String> atuais, String nova) {
        return condicoes(atuais).viraAoReceber(condicao(nova)).name();
    }

    @Override
    public boolean naoAge(Set<String> condicoes) {
        return condicoes(condicoes).naoAge();
    }

    /** No OP a concentração não é uma marca da ficha. */
    @Override
    public String mudarCondicoes(Personagem personagem, UnaryOperator<Set<String>> mudanca) {
        agentes.mudar(PersonagemOp.de(personagem),
                a -> a.comCondicoes(condicoes(mudanca.apply(codigos(new Condicoes(a.condicoes())))).marcadas()));
        return null;
    }

    @Override
    public boolean continua(Personagem personagem, String condicao) {
        return false;
    }

    @Override
    public String concentracaoDe(Personagem personagem) {
        return null;
    }

    @Override
    public int rolarIniciativa(Combatente quem, Personagem personagem) {
        Teste teste = personagem != null ? daFicha(personagem)
                : quem.getConteudoId() != null
                        ? ameacas.ameaca(quem.getConteudoId()).teste(Pericia.INICIATIVA, condicoes(quem.condicoes()))
                        : new Teste(1, false, quem.getModificador());
        return rolador.rolar(teste.expressao(), RolagemDoAgenteService.modo(teste)).total();
    }

    @Override
    public int rolarIniciativaDoDono(Personagem personagem, long donoId, PedidoDeIniciativa pedido) {
        Teste teste = daFicha(personagem).com(pedido.dadosAMais(), 0);
        return rolagens.rolar(donoId, personagem.getId(), "Iniciativa", teste.expressao(), RolagemDoAgenteService.modo(teste)).total();
    }

    private Teste daFicha(Personagem personagem) {
        return agentes.calcular(PersonagemOp.de(personagem)).pericia(Pericia.INICIATIVA).teste();
    }

    /** Morrendo ou enlouquecendo, cada turno que começa conta sozinho. */
    @Override
    public String comecarTurno(Personagem personagem) {
        PersonagemOp p = PersonagemOp.de(personagem);
        Recursos antes = p.getFicha().recursos();
        Recursos depois = antes.comecarTurno();
        if (depois.equals(antes)) {
            return null;
        }
        agentes.mudar(p, a -> a.comRecursos(depois));
        List<String> partes = new ArrayList<>();
        contar(antes.morte(), depois.morte(), "Morrendo", "Morreu", partes);
        contar(antes.loucura(), depois.loucura(), "Enlouquecendo", "Enlouqueceu de vez", partes);
        return String.join(". ", partes);
    }

    private static void contar(Beira antes, Beira depois, String nome, String fim, List<String> partes) {
        if (!antes.equals(depois)) {
            partes.add(depois.perdido() ? fim : nome + ": turno " + depois.turnos() + " de " + Beira.TURNOS_ATE_O_FIM);
        }
    }

    @Override
    public Map<String, Object> retratar(Personagem personagem) {
        return json.convertValue(Retrato.de(PersonagemOp.de(personagem).getFicha()), new TypeReference<>() {
        });
    }

    @Override
    public boolean voltarA(Personagem personagem, Map<String, Object> deveEstar, Map<String, Object> antes) {
        PersonagemOp p = PersonagemOp.de(personagem);
        if (!Retrato.de(p.getFicha()).equals(json.convertValue(deveEstar, Retrato.class))) {
            return false;
        }
        Retrato volta = json.convertValue(antes, Retrato.class);
        agentes.mudar(p, a -> a.comRecursos(volta.recursos()).comCondicoes(volta.condicoes()));
        return true;
    }

    static Condicoes condicoes(Set<String> codigos) {
        return new Condicoes(codigos.stream().map(CombateDoOp::condicao).collect(Collectors.toSet()));
    }

    private static Set<String> codigos(Condicoes condicoes) {
        return condicoes.marcadas().stream().map(Enum::name).collect(Collectors.toSet());
    }

    private static Condicao condicao(String codigo) {
        try {
            return Condicao.valueOf(codigo);
        } catch (IllegalArgumentException e) {
            throw new RegraVioladaException(List.of("Condição desconhecida: " + codigo));
        }
    }
}
