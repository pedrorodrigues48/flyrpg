package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.dnd5e.Raca;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** O texto dos traços das raças. */
class TracosTest {

    private static final Map<String, List<?>> TRACOS = SrdDeTeste.catalogo("tracos").stream()
            .collect(Collectors.toMap(ArquivoDoSrd.Entrada::codigo, e -> (List<?>) e.dados().get("tracos")));

    @Test
    void todaRacaTemEntradaESoOHumanoNaoTemTraco() {
        assertThat(TRACOS.keySet()).containsAll(Racas.todas().stream().map(Raca::codigo).toList()).contains("acolito").hasSize(10);
        assertThat(TRACOS.entrySet().stream().filter(e -> e.getValue().isEmpty()).map(Map.Entry::getKey)).containsExactly("humano");
    }

    @Test
    void aTabelaDosDragoesTemOsDez() {
        String ancestralidade = TRACOS.get("draconato").getFirst().toString();
        assertThat(ancestralidade).contains("| Verde | veneno | cone de 4,5 m (salvaguarda de Constituição) |")
                .contains("| Negro | ácido | linha de 9 m (salvaguarda de Destreza) |");
        assertThat(ancestralidade.lines().filter(l -> l.startsWith("|"))).hasSize(11);
    }

    @Test
    void osNomesDasMagiasEntramNoTexto() {
        assertThat(TRACOS.get("tiefling").toString()).contains("Taumaturgia").doesNotContain("[thaumaturgy]");
    }
}
