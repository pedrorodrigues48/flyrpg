package br.com.flyrpg.combate;

import br.com.flyrpg.combate.dto.PedidoDeIniciativa;
import br.com.flyrpg.condicao.EstadoService;
import br.com.flyrpg.condicao.RetratoDoEstado;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Dano;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
class CombateDoDnd5e implements RegrasDoCombate {

    private final PersonagemService personagens;
    private final EstadoService estados;
    private final RolagemService rolagens;
    private final FonteAleatoria fonte;
    private final JsonMapper json;

    CombateDoDnd5e(PersonagemService personagens, EstadoService estados, RolagemService rolagens, FonteAleatoria fonte,
                   JsonMapper json) {
        this.personagens = personagens;
        this.estados = estados;
        this.rolagens = rolagens;
        this.fonte = fonte;
        this.json = json;
    }

    @Override
    public Sistema sistema() {
        return Sistema.DND_5E;
    }

    @Override
    public String nomeDaCondicao(String codigo) {
        return condicao(codigo).nome();
    }

    @Override
    public Set<String> receber(Set<String> atuais, String nova) {
        return codigos(condicoes(atuais).aplicar(condicao(nova)));
    }

    @Override
    public String vira(Set<String> atuais, String nova) {
        return nova;
    }

    @Override
    public boolean naoAge(Set<String> condicoes) {
        return condicoes(condicoes).incapacitado();
    }

    @Override
    public String mudarCondicoes(Personagem personagem, UnaryOperator<Set<String>> mudanca) {
        return estados.mudarCondicoesNaMesa(PersonagemDnd5e.de(personagem),
                atuais -> new Condicoes(condicoes(mudanca.apply(codigos(atuais))).marcadas(), atuais.exaustao()));
    }

    /** Quem está a 0 PV continua inconsciente, com ou sem o prazo da magia. */
    @Override
    public boolean continua(Personagem personagem, String condicao) {
        return condicao.equals(Condicao.INCONSCIENTE.name()) && PersonagemDnd5e.de(personagem).getPontosDeVida().caido();
    }

    @Override
    public String concentracaoDe(Personagem personagem) {
        return estados.concentracaoDe(PersonagemDnd5e.de(personagem));
    }

    /** Regra: 1d20 mais o modificador de Destreza. */
    @Override
    public int rolarIniciativa(Combatente quem, Personagem personagem) {
        return fonte.rolar(20) + quem.getModificador();
    }

    /** Regra: a iniciativa é um teste de Destreza, então as condições pesam nela. */
    @Override
    public int rolarIniciativaDoDono(Personagem personagem, long donoId, PedidoDeIniciativa pedido) {
        PersonagemDnd5e p = PersonagemDnd5e.de(personagem);
        Modo dasCondicoes = p.getCondicoes().modoDeTeste();
        Modo comTudo = Condicoes.combinar(pedido.modo() == Modo.VANTAGEM || dasCondicoes == Modo.VANTAGEM,
                pedido.modo() == Modo.DESVANTAGEM || dasCondicoes == Modo.DESVANTAGEM);
        int bonus = personagens.calcularFicha(p).iniciativa();
        return rolagens.rolar(donoId, p.getId(), "Iniciativa", Dano.somar("1d20", bonus), comTudo).total();
    }

    @Override
    public String comecarTurno(Personagem personagem) {
        return null;
    }

    @Override
    public Map<String, Object> retratar(Personagem personagem) {
        return json.convertValue(estados.retratar(PersonagemDnd5e.de(personagem)), new TypeReference<>() {
        });
    }

    @Override
    public boolean voltarA(Personagem personagem, Map<String, Object> deveEstar, Map<String, Object> antes) {
        return estados.voltarA(PersonagemDnd5e.de(personagem), json.convertValue(deveEstar, RetratoDoEstado.class),
                json.convertValue(antes, RetratoDoEstado.class));
    }

    static Condicoes condicoes(Set<String> codigos) {
        return new Condicoes(codigos.stream().map(CombateDoDnd5e::condicao).collect(Collectors.toSet()), 0);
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
