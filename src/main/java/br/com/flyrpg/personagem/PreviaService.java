package br.com.flyrpg.personagem;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.personagem.dto.PedidoDePrevia;
import br.com.flyrpg.personagem.dto.PreviaDto;
import br.com.flyrpg.personagem.dto.PreviaDto.Numeros;
import br.com.flyrpg.personagem.dto.PreviaDto.PericiaDaPrevia;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeFicha;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.DadosDaFicha;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.Ficha.ValorDeAtributo;
import br.com.flyrpg.regras.dnd5e.Modificadores;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A ficha tomando forma durante a criação. Usa as mesmas contas da ficha de verdade e não guarda nada. */
@Service
public class PreviaService {

    /** Ocupa o lugar do atributo que falta; nada que dependa dele sai na resposta. */
    private static final int PROVISORIO = 10;
    private static final int MENOR = 3;
    private static final int MAIOR = 18;

    private final CalculadoraDeFicha calculadora;
    private final OrigemDoPersonagem origens;
    private final FonteDasCaracteristicas caracteristicas;

    public PreviaService(CalculadoraDeFicha calculadora, OrigemDoPersonagem origens, FonteDasCaracteristicas caracteristicas) {
        this.calculadora = calculadora;
        this.origens = origens;
        this.caracteristicas = caracteristicas;
    }

    @Transactional(readOnly = true)
    public PreviaDto ver(long usuarioId, PedidoDePrevia pedido) {
        Raca raca = achar("Raça", pedido.raca(), origens.racaVisivel(pedido.raca(), usuarioId));
        Classe classe = achar("Classe", pedido.classe(), Classes.porCodigo(pedido.classe()));
        Antecedente antecedente = achar("Antecedente", pedido.antecedente(),
                origens.antecedenteVisivel(pedido.antecedente(), usuarioId));
        Map<Atributo, Integer> dados = pedido.atributos();
        if (dados.values().stream().anyMatch(v -> v < MENOR || v > MAIOR)) {
            throw new RegraVioladaException(List.of("Cada atributo vai de 3 a 18 antes dos bônus da raça"));
        }

        Map<Atributo, Integer> bonus = bonusDaRaca(raca, pedido.atributosDaRaca());
        Set<Pericia> pericias = EnumSet.noneOf(Pericia.class);
        pericias.addAll(pedido.pericias());
        if (raca != null) {
            pericias.addAll(raca.pericias());
        }
        if (antecedente != null) {
            pericias.addAll(antecedente.pericias());
        }
        Ficha ficha = raca == null || classe == null ? null
                : calculadora.calcular(new DadosDaFicha(raca, classe, 1, somar(dados, bonus), pericias, Set.of(),
                        classe.salvaguardas(), classe.dadoDeVida(), null, false)
                        .com(caracteristicas.deNovo(classe, origens.daRacaVisivel(pedido.raca(), usuarioId),
                                origens.doAntecedenteVisivel(pedido.antecedente(), usuarioId))));

        Map<Atributo, ValorDeAtributo> atributos = new EnumMap<>(Atributo.class);
        if (ficha != null) {
            dados.keySet().forEach(a -> atributos.put(a, ficha.atributos().get(a)));
            ficha.pericias().forEach((pericia, valor) -> {
                if (valor.proficiente()) {
                    pericias.add(pericia);
                }
            });
        }
        boolean completa = ficha != null && dados.size() == Atributo.values().length;
        return new PreviaDto(bonus, atributos,
                completa ? new Numeros(ficha.pvMaximo(), ficha.classeDeArmadura(), ficha.iniciativa(),
                        ficha.percepcaoPassiva(), ficha.bonusDeProficiencia()) : null,
                ficha != null ? Integer.valueOf(ficha.deslocamento()) : raca == null ? null : raca.deslocamento(),
                classe == null ? Set.of() : classe.salvaguardas(),
                pericias.stream().map(p -> new PericiaDaPrevia(p,
                        ficha != null && dados.containsKey(p.atributo()) ? ficha.pericia(p) : null)).toList(),
                classe == null ? List.of() : Progressoes.da(classe).ganhosNo(1));
    }

    /** Sem código, a pessoa ainda não escolheu; com um que ela não pode ver, é como se não existisse. */
    private static <T> T achar(String oQue, String codigo, Optional<T> achado) {
        if (codigo != null && achado.isEmpty()) {
            throw new NaoEncontradoException(oQue + " não existe: " + codigo);
        }
        return achado.orElse(null);
    }

    private static Map<Atributo, Integer> bonusDaRaca(Raca raca, Set<Atributo> escolhidos) {
        Map<Atributo, Integer> bonus = new EnumMap<>(Atributo.class);
        if (raca != null) {
            bonus.putAll(raca.bonusDeAtributo());
            escolhidos.stream().filter(a -> !raca.atributosProibidosNaEscolha().contains(a))
                    .limit(raca.atributosAEscolher()).forEach(a -> bonus.merge(a, 1, Integer::sum));
        }
        return bonus;
    }

    private static Atributos somar(Map<Atributo, Integer> dados, Map<Atributo, Integer> bonus) {
        Atributos total = new Atributos(PROVISORIO, PROVISORIO, PROVISORIO, PROVISORIO, PROVISORIO, PROVISORIO);
        for (Atributo atributo : Atributo.values()) {
            total = total.com(atributo, Math.max(Modificadores.VALOR_MINIMO,
                    dados.getOrDefault(atributo, PROVISORIO) + bonus.getOrDefault(atributo, 0)));
        }
        return total;
    }
}
