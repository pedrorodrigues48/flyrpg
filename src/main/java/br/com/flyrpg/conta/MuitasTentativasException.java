package br.com.flyrpg.conta;

import br.com.flyrpg.comum.ErroDaApi;
import java.time.Duration;
import org.springframework.http.HttpStatus;

/** 429: errou a senha vezes demais. Nem a senha certa entra até a espera acabar. */
public class MuitasTentativasException extends ErroDaApi {

    public MuitasTentativasException(Duration falta) {
        super(HttpStatus.TOO_MANY_REQUESTS, "Muitas tentativas",
                "Foram tentativas demais. Espere " + minutos(falta) + " e tente de novo");
    }

    private static String minutos(Duration falta) {
        long minutos = Math.max(1, Math.ceilDiv(falta.toSeconds(), 60L));
        return minutos == 1 ? "1 minuto" : minutos + " minutos";
    }
}
