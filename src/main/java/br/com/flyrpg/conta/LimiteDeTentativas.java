package br.com.flyrpg.conta;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Impede alguém de testar senhas sem parar. Conta por e-mail E pelo endereço de quem tenta: se contasse
 * só pelo e-mail, errar a senha dos outros de propósito deixaria a pessoa sem entrar.
 *
 * Fica na memória: reiniciar a API zera a conta.
 */
@Component
public class LimiteDeTentativas {

    static final int MAXIMO = 5;
    static final Duration ESPERA = Duration.ofMinutes(5);
    private static final int CHEIO = 10_000;

    private record Tentativas(int quantas, Instant desde) {

        boolean venceu(Instant agora) {
            return agora.isAfter(desde.plus(ESPERA));
        }
    }

    private final Map<String, Tentativas> porQuem = new ConcurrentHashMap<>();
    private final Clock relogio;

    public LimiteDeTentativas() {
        this(Clock.systemUTC());
    }

    LimiteDeTentativas(Clock relogio) {
        this.relogio = relogio;
    }

    /**
     * Chame ANTES de conferir a senha: se contasse só depois do erro, cem pedidos ao mesmo tempo
     * passariam todos antes de o primeiro ser contado.
     */
    public void contar(String email, String endereco) {
        Instant agora = relogio.instant();
        esquecerVencidas(agora);
        Tentativas atual = porQuem.compute(chave(email, endereco), (chave, antes) ->
                antes == null || antes.venceu(agora) ? new Tentativas(1, agora)
                        : new Tentativas(antes.quantas() + 1, antes.desde()));
        if (atual.quantas() > MAXIMO) {
            throw new MuitasTentativasException(Duration.between(agora, atual.desde().plus(ESPERA)));
        }
    }

    /** Acertou a senha: a conta volta para zero. */
    public void zerar(String email, String endereco) {
        porQuem.remove(chave(email, endereco));
    }

    private void esquecerVencidas(Instant agora) {
        if (porQuem.size() >= CHEIO) {
            porQuem.values().removeIf(tentativas -> tentativas.venceu(agora));
        }
    }

    private static String chave(String email, String endereco) {
        return email + " de " + endereco;
    }
}
