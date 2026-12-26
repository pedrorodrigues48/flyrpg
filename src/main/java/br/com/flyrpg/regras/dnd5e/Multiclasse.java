package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * O que uma classe pede e dá a quem entra nela depois de já ter outra.
 *
 * @param requisitos        os atributos que precisam ser 13 ou mais
 * @param bastaUm           se um deles já serve (Guerreiro: FOR ou DES)
 * @param treino            as armas que passa a saber usar
 * @param periciasAEscolher quantas perícias ganha
 * @param opcoesDePericia   de onde escolhe
 */
public record Multiclasse(String classe, List<Atributo> requisitos, boolean bastaUm, TreinoComArmas treino,
                          int periciasAEscolher, Set<Pericia> opcoesDePericia) {

    public static final int MINIMO = 13;

    public Multiclasse {
        requisitos = List.copyOf(requisitos);
        opcoesDePericia = Set.copyOf(opcoesDePericia);
    }

    /** O que falta nos atributos (sem itens nem efeitos), ou vazio se pode. */
    public List<String> faltaEm(Atributos atributos, String nomeDaClasse) {
        List<Atributo> baixos = requisitos.stream().filter(a -> atributos.valor(a) < MINIMO).toList();
        if (baixos.isEmpty() || (bastaUm && baixos.size() < requisitos.size())) {
            return List.of();
        }
        return List.of(nomeDaClasse + " pede " + requisitos.stream().map(a -> a.sigla() + " " + MINIMO)
                .collect(Collectors.joining(bastaUm ? " ou " : " e ")));
    }

    /**
     * Os espaços de quem tem estas classes.
     *
     * @param espacos os comuns; os do Bruxo, se ele for a única classe que conjura
     * @param pacto   os do Bruxo, quando existem junto com os comuns
     */
    public record EspacosJuntos(Espacos espacos, Espacos pacto) {
    }

    /**
     * Regra: com uma classe que conjura, vale a tabela dela. Com mais, soma os níveis das completas com metade dos
     * níveis de Paladino e Patrulheiro e usa a tabela completa. A Magia de Pacto fica à parte.
     */
    public static EspacosJuntos espacos(List<NivelDeClasse> classes) {
        List<NivelDeClasse> comuns = new ArrayList<>();
        Espacos pacto = Espacos.NENHUM;
        int juntos = 0;
        for (NivelDeClasse c : classes) {
            TipoDeConjurador tipo = Conjuracoes.da(c.classe()).map(Conjuracao::tipo).orElse(null);
            if (tipo == TipoDeConjurador.PACTO) {
                pacto = Espacos.cheios(tipo, c.nivel());
            } else if (tipo != null && !Espacos.cheios(tipo, c.nivel()).maximo().isEmpty()) {
                comuns.add(c);
                juntos += tipo == TipoDeConjurador.MEIO ? c.nivel() / 2 : c.nivel();
            }
        }
        if (comuns.isEmpty()) {
            return new EspacosJuntos(pacto, Espacos.NENHUM);
        }
        Espacos espacos = comuns.size() == 1
                ? Conjuracoes.da(comuns.getFirst().classe()).orElseThrow().espacosNo(comuns.getFirst().nivel())
                : Espacos.cheios(TipoDeConjurador.COMPLETO, juntos);
        return new EspacosJuntos(espacos, pacto);
    }
}
