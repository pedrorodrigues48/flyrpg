package br.com.flyrpg.sessao;

import br.com.flyrpg.combate.CombateService;
import br.com.flyrpg.handout.Handout;
import br.com.flyrpg.handout.HandoutRepository;
import br.com.flyrpg.tesouro.Entrega;
import br.com.flyrpg.tesouro.EntregaRepository;
import br.com.flyrpg.wiki.Entrada;
import br.com.flyrpg.wiki.EntradaRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Junta o que o portal registrou no dia da sessão, para o mestre não escrever o resumo do zero.
 * Só entra o que a mesa já podia ver: o resumo é lido por todos.
 */
@Component
class RascunhoDoResumo {

    /** A mesa pode começar um pouco antes da hora e passar da meia-noite. */
    private static final Duration ANTES = Duration.ofHours(2);
    private static final Duration DEPOIS = Duration.ofHours(18);

    private final EntregaRepository entregas;
    private final HandoutRepository handouts;
    private final EntradaRepository wiki;
    private final CombateService combates;

    RascunhoDoResumo(EntregaRepository entregas, HandoutRepository handouts, EntradaRepository wiki, CombateService combates) {
        this.entregas = entregas;
        this.handouts = handouts;
        this.wiki = wiki;
        this.combates = combates;
    }

    /** @param quando a hora marcada; sem ela, vale o último dia */
    String montar(long campanhaId, Instant quando) {
        Instant de = quando == null ? Instant.now().minus(ANTES).minus(DEPOIS) : quando.minus(ANTES);
        Instant ate = de.plus(ANTES).plus(DEPOIS);
        List<String> linhas = new ArrayList<>();
        combates.rodadasEntre(campanhaId, de, ate).ifPresent(rodadas ->
                linhas.add(rodadas == 1 ? "Um combate de 1 rodada." : "Um combate de " + rodadas + " rodadas."));
        handouts.findByCampanhaIdAndReveladoTrueAndReveladoEmBetweenOrderByReveladoEm(campanhaId, de, ate).stream()
                .map(Handout::getTitulo).forEach(titulo -> linhas.add("O grupo descobriu: " + titulo + "."));
        wiki.findByCampanhaIdAndReveladaTrueAndAtualizadoEmBetweenOrderByAtualizadoEm(campanhaId, de, ate).stream()
                .map(Entrada::getTitulo).forEach(titulo -> linhas.add("Na wiki: " + titulo + "."));
        entregas.findByCampanhaIdAndCriadoEmBetweenOrderById(campanhaId, de, ate).stream()
                .map(RascunhoDoResumo::escrever).forEach(linhas::add);
        return String.join("\n", linhas);
    }

    private static String escrever(Entrega e) {
        return e.getPersonagem() + ": " + e.getEntregue() + (e.getDescricao().isEmpty() ? "" : " (" + e.getDescricao() + ")") + ".";
    }
}
