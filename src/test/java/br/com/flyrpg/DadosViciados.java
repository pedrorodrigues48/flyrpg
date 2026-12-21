package br.com.flyrpg;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.FonteAleatoriaPadrao;
import java.util.ArrayDeque;
import java.util.Deque;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Os dados da API nos testes. O teste diz o que vai cair com
 * {@code dados.proximos(20, 3)}; quando a fila acaba, volta a ser aleatório.
 */
public class DadosViciados implements FonteAleatoria {

    private final Deque<Integer> fila = new ArrayDeque<>();
    private final FonteAleatoria aleatoria = new FonteAleatoriaPadrao();

    public void proximos(int... valores) {
        for (int valor : valores) {
            fila.add(valor);
        }
    }

    public void esquecer() {
        fila.clear();
    }

    @Override
    public int rolar(int faces) {
        return fila.isEmpty() ? aleatoria.rolar(faces) : fila.poll();
    }

    @TestConfiguration(proxyBeanMethods = false)
    public static class Configuracao {

        /** @Primary: no lugar da fonte aleatória de verdade. */
        @Bean
        @Primary
        DadosViciados dadosViciados() {
            return new DadosViciados();
        }
    }
}
