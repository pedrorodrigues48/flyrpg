package br.com.flyrpg.conta;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class LimiteDeTentativasTest {

    private static final String PEDRO = "pedro@flyrpg.dev";
    private static final String CASA = "200.1.1.1";
    private static final String ESTRANHO = "66.6.6.6";

    /** Um relógio que só anda quando o teste manda. */
    private static final class Relogio extends Clock {
        private Instant agora = Instant.parse("2026-01-01T12:00:00Z");

        void andar(Duration quanto) {
            agora = agora.plus(quanto);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }
    }

    private final Relogio relogio = new Relogio();
    private final LimiteDeTentativas limite = new LimiteDeTentativas(relogio);

    private void errar(int vezes, String email, String endereco) {
        IntStream.range(0, vezes).forEach(i -> limite.contar(email, endereco));
    }

    @Test
    void aSextaTentativaSeguidaEhRecusada() {
        errar(5, PEDRO, CASA);
        var erro = assertThrows(MuitasTentativasException.class, () -> limite.contar(PEDRO, CASA));
        assertEquals("Foram tentativas demais. Espere 5 minutos e tente de novo", erro.getMessage());
    }

    @Test
    void depoisDaEsperaPodeDeNovo() {
        errar(5, PEDRO, CASA);
        relogio.andar(Duration.ofMinutes(4).plusSeconds(30));
        var erro = assertThrows(MuitasTentativasException.class, () -> limite.contar(PEDRO, CASA));
        assertEquals("Foram tentativas demais. Espere 1 minuto e tente de novo", erro.getMessage());
        relogio.andar(Duration.ofSeconds(31));
        assertDoesNotThrow(() -> errar(5, PEDRO, CASA));
    }

    @Test
    void acertarZeraAConta() {
        errar(4, PEDRO, CASA);
        limite.zerar(PEDRO, CASA);
        assertDoesNotThrow(() -> errar(5, PEDRO, CASA));
    }

    @Test
    void quemErraDePropositoNaoTrancaADonaDaConta() {
        assertThrows(MuitasTentativasException.class, () -> errar(50, PEDRO, ESTRANHO));
        assertDoesNotThrow(() -> limite.contar(PEDRO, CASA));
    }

    @Test
    void errarUmaContaNaoTrancaAsOutrasDaMesmaCasa() {
        assertThrows(MuitasTentativasException.class, () -> errar(50, PEDRO, CASA));
        assertDoesNotThrow(() -> limite.contar("bia@flyrpg.dev", CASA));
    }

    @Test
    void cemPedidosJuntosNaoPassamDoLimite() {
        AtomicInteger passaram = new AtomicInteger();
        IntStream.range(0, 100).parallel().forEach(i -> {
            try {
                limite.contar(PEDRO, CASA);
                passaram.incrementAndGet();
            } catch (MuitasTentativasException recusada) {
                // é o esperado para as outras 95
            }
        });
        assertEquals(LimiteDeTentativas.MAXIMO, passaram.get());
    }
}
