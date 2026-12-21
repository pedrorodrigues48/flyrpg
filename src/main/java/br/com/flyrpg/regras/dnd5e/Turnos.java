package br.com.flyrpg.regras.dnd5e;

import java.util.Comparator;
import java.util.List;

/** A ordem de iniciativa e de quem é a vez. */
public final class Turnos {

    /** Quem está no combate. Sem iniciativa ainda, não entra na ordem. */
    public record Participante(long id, Integer iniciativa, boolean ativo) {
    }

    /** De quem é a vez e em que rodada (1 a partir do começo). */
    public record Vez(Long participanteId, int rodada) {
    }

    private Turnos() {
    }

    /** Maior iniciativa primeiro; quem ainda não tem vai para o fim. Empate: quem entrou antes. */
    public static List<Participante> ordenar(List<Participante> participantes) {
        return participantes.stream()
                .sorted(Comparator.comparing(Participante::iniciativa, Comparator.nullsLast(Comparator.<Integer>reverseOrder()))
                        .thenComparingLong(Participante::id))
                .toList();
    }

    /**
     * Passa a vez para o próximo participante ativo com iniciativa. Quando volta ao começo da ordem,
     * a rodada sobe. Sem ninguém para jogar, a vez fica vazia.
     */
    public static Vez proxima(List<Participante> participantes, Long atual, int rodada) {
        List<Participante> ordem = ordenar(participantes).stream().filter(p -> p.iniciativa() != null).toList();
        int posicaoAtual = -1;
        for (int i = 0; i < ordem.size(); i++) {
            if (atual != null && ordem.get(i).id() == atual) {
                posicaoAtual = i;
            }
        }
        for (int passo = 1; passo <= ordem.size(); passo++) {
            int indice = posicaoAtual + passo;
            Participante candidato = ordem.get(indice % ordem.size());
            if (candidato.ativo()) {
                boolean deuAVolta = posicaoAtual >= 0 && indice >= ordem.size();
                return new Vez(candidato.id(), deuAVolta ? rodada + 1 : rodada);
            }
        }
        return new Vez(null, rodada);
    }
}
