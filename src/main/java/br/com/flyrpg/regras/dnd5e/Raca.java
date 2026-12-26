package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.Caracteristica.Usos;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Uma raça (já com a sub-raça, ex.: Anão da Colina), do SRD ou criada por alguém.
 * Os efeitos ficam nos "efeitos" do conteúdo, como nos talentos.
 *
 * @param bonusDeAtributo           bônus fixos, ex.: CON +2
 * @param atributosAEscolher        quantos atributos diferentes o jogador escolhe pra ganhar +1 (Meio-Elfo: 2)
 * @param atributosProibidosNaEscolha atributos que não podem ser escolhidos (Meio-Elfo: CAR, que já ganhou +2)
 * @param pericias                  perícias que a raça já dá
 * @param periciasAEscolher         quantas perícias quaisquer o jogador escolhe (Meio-Elfo: 2)
 * @param pvExtraPorNivel           PV a mais por nível (Anão da Colina: 1)
 * @param semPenalidadeDeArmaduraPesada o deslocamento não cai com armadura pesada (Anão)
 * @param saberes                   os idiomas e as ferramentas que a raça dá
 * @param armas                     códigos das armas em que ela dá treino
 * @param criticoExtra              um dado de dano a mais no crítico corpo a corpo (Meio-Orc)
 * @param descricao                 o que ela faz, em texto; aparece nas características
 * @param usos                      quantas vezes dá para usar por descanso, ou null
 * @param ativavel                  os efeitos só valem depois de usar, enquanto durar
 */
public record Raca(String codigo, String nome, Tamanho tamanho, int deslocamento,
                   Map<Atributo, Integer> bonusDeAtributo,
                   int atributosAEscolher, Set<Atributo> atributosProibidosNaEscolha,
                   Set<Pericia> pericias, int periciasAEscolher,
                   int pvExtraPorNivel, boolean semPenalidadeDeArmaduraPesada, Saberes saberes,
                   Set<String> armas, boolean criticoExtra, String descricao, Usos usos, boolean ativavel) {

    public static final int MAIOR_BONUS = 4;
    public static final int MAIOR_DESLOCAMENTO = 120;
    /** Com mais que isto, sobraria pouco para a classe escolher. */
    public static final int MAXIMO_DE_PERICIAS = 4;

    public Raca {
        Map<Atributo, Integer> bonus = new EnumMap<>(Atributo.class);
        if (bonusDeAtributo != null) {
            bonusDeAtributo.forEach((atributo, valor) -> {
                if (valor != null && valor != 0) {
                    bonus.put(atributo, valor);
                }
            });
        }
        bonusDeAtributo = Map.copyOf(bonus);
        atributosProibidosNaEscolha = atributosProibidosNaEscolha == null ? Set.of() : Set.copyOf(atributosProibidosNaEscolha);
        pericias = pericias == null ? Set.of() : Set.copyOf(pericias);
        saberes = saberes == null ? Saberes.NENHUM : saberes;
        armas = armas == null ? Set.of() : Set.copyOf(armas);
        descricao = descricao == null ? "" : descricao.strip();
    }

    /** As do SRD: sem descrição nem usos. */
    public Raca(String codigo, String nome, Tamanho tamanho, int deslocamento, Map<Atributo, Integer> bonusDeAtributo,
                int atributosAEscolher, Set<Atributo> atributosProibidosNaEscolha, Set<Pericia> pericias,
                int periciasAEscolher, int pvExtraPorNivel, boolean semPenalidadeDeArmaduraPesada, Saberes saberes) {
        this(codigo, nome, tamanho, deslocamento, bonusDeAtributo, atributosAEscolher, atributosProibidosNaEscolha, pericias,
                periciasAEscolher, pvExtraPorNivel, semPenalidadeDeArmaduraPesada, saberes, Set.of(), false, "", null, false);
    }

    public Raca comArmas(String... novas) {
        return new Raca(codigo, nome, tamanho, deslocamento, bonusDeAtributo, atributosAEscolher, atributosProibidosNaEscolha,
                pericias, periciasAEscolher, pvExtraPorNivel, semPenalidadeDeArmaduraPesada, saberes, Set.of(novas),
                criticoExtra, descricao, usos, ativavel);
    }

    /** O texto, os efeitos e os usos dela, pelo mesmo caminho das características da classe. */
    public Optional<Caracteristica> caracteristica(List<Efeito> efeitos) {
        return Caracteristica.solta(codigo, nome, descricao, efeitos, usos, ativavel);
    }

    /** O que há de errado; vazio se está certo. */
    public List<String> erros() {
        List<String> erros = new ArrayList<>(Caracteristica.errosDaSolta(descricao, usos, ativavel));
        if (tamanho == null) {
            erros.add("Escolha o tamanho");
        }
        if (deslocamento < 0 || deslocamento > MAIOR_DESLOCAMENTO) {
            erros.add("O deslocamento vai de 0 a 36 m");
        }
        if (bonusDeAtributo.values().stream().anyMatch(v -> v < -2 || v > MAIOR_BONUS)) {
            erros.add("O bônus de cada atributo vai de -2 a +" + MAIOR_BONUS);
        }
        if (atributosAEscolher < 0 || atributosAEscolher > Atributo.values().length - atributosProibidosNaEscolha.size()) {
            erros.add("Não há tantos atributos para escolher o +1");
        }
        if (pericias.size() > MAXIMO_DE_PERICIAS || periciasAEscolher < 0 || periciasAEscolher > MAXIMO_DE_PERICIAS) {
            erros.add("A raça dá até " + MAXIMO_DE_PERICIAS + " perícias prontas e " + MAXIMO_DE_PERICIAS + " à escolha");
        }
        if (pvExtraPorNivel < 0 || pvExtraPorNivel > 5) {
            erros.add("Os PV a mais por nível vão de 0 a 5");
        }
        if (armas.size() > 40 || armas.stream().anyMatch(a -> a.length() > 100)) {
            erros.add("O treino com armas não serve");
        }
        erros.addAll(saberes.erros());
        return erros;
    }
}
