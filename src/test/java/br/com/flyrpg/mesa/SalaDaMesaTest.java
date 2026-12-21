package br.com.flyrpg.mesa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.mesa.SalaDaMesa.Aparecendo;
import br.com.flyrpg.mesa.SalaDaMesa.Presente;
import java.util.List;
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
}
