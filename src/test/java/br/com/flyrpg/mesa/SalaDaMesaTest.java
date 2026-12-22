package br.com.flyrpg.mesa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.mesa.SalaDaMesa.Aparecendo;
import br.com.flyrpg.mesa.SalaDaMesa.Presente;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class SalaDaMesaTest {

    private final SalaDaMesa<String> sala = new SalaDaMesa<>();

    @Test
    void todosOuvemOEventoMasSoOMestreOuveOSecreto() {
        sala.entrar(1, new Presente<>("aba-ana", 10, "Ana", true));
        sala.entrar(1, new Presente<>("aba-pedro", 20, "Pedro", false));

        assertEquals(List.of("aba-ana", "aba-pedro"), sala.destinatarios(1, false));
        assertEquals(List.of("aba-ana"), sala.destinatarios(1, true));
    }

    @Test
    void cadaMesaTemSuaSala() {
        sala.entrar(1, new Presente<>("a", 10, "Ana", true));
        sala.entrar(2, new Presente<>("b", 11, "Caio", true));

        assertEquals(List.of("a"), sala.destinatarios(1, false));
        assertEquals(List.of("b"), sala.destinatarios(2, false));
        assertTrue(sala.destinatarios(3, false).isEmpty());
    }

    @Test
    void presentesAparecemUmaVezSoComOMestrePrimeiro() {
        sala.entrar(1, new Presente<>("aba-pedro-1", 20, "Pedro", false));
        sala.entrar(1, new Presente<>("aba-pedro-2", 20, "Pedro", false));
        sala.entrar(1, new Presente<>("aba-ana", 10, "Ana", true));

        assertEquals(List.of(new Aparecendo("Ana", true), new Aparecendo("Pedro", false)), sala.presentes(1));
    }

    @Test
    void quemSaiDeixaDeReceberEASalaVazialimpa() {
        sala.entrar(1, new Presente<>("a", 10, "Ana", true));
        sala.entrar(1, new Presente<>("b", 20, "Pedro", false));

        sala.sair(1, "a");
        assertEquals(List.of("b"), sala.destinatarios(1, false));
        assertEquals(List.of(new Aparecendo("Pedro", false)), sala.presentes(1));

        sala.sair(1, "b");
        assertTrue(sala.presentes(1).isEmpty());
        sala.sair(1, "nunca-entrou"); // não quebra
    }

    /** Recarregar a página: um sai (o último) no mesmo instante em que outro entra. */
    @Test
    void quemEntraEnquantoOUltimoSaiContinuaNaSala() throws Exception {
        ExecutorService duas = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < 20_000; i++) {
                SalaDaMesa<String> nova = new SalaDaMesa<>();
                nova.entrar(1, new Presente<>("velha", 10, "Ana", true));
                CyclicBarrier juntos = new CyclicBarrier(2);
                var sai = duas.submit(() -> {
                    juntos.await();
                    nova.sair(1, "velha");
                    return null;
                });
                var entra = duas.submit(() -> {
                    juntos.await();
                    nova.entrar(1, new Presente<>("nova", 20, "Pedro", false));
                    return null;
                });
                sai.get(5, TimeUnit.SECONDS);
                entra.get(5, TimeUnit.SECONDS);
                assertEquals(List.of("nova"), nova.destinatarios(1, false), "sumiu na rodada " + i);
            }
        } finally {
            duas.shutdownNow();
        }
    }
}
