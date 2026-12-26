package br.com.flyrpg.inicio;

import br.com.flyrpg.regras.Sistema;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * O nome que as telas mostram para cada sistema. O do OP pode ser trocado no .env de cada um.
 *
 * @param nomeDoOp vazio vale como "OP"
 */
@ConfigurationProperties("flyrpg.sistemas")
public record NomesDosSistemas(String nomeDoOp) {

    public NomesDosSistemas {
        nomeDoOp = nomeDoOp == null || nomeDoOp.isBlank() ? "OP" : nomeDoOp.strip();
    }

    public String de(Sistema sistema) {
        return switch (sistema) {
            case DND_5E -> "D&D 5e";
            case OP -> nomeDoOp;
        };
    }
}
