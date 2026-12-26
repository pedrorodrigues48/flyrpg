package br.com.flyrpg.inicio;

import br.com.flyrpg.regras.Sistema;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * O nome que as telas mostram para cada sistema. O do OP pode ser trocado no .env de cada um; a versão das regras
 * vem sempre no fim.
 *
 * @param nomeDoOp sem a versão, que é somada aqui; vazio vale como "OP"
 */
@ConfigurationProperties("flyrpg.sistemas")
public record NomesDosSistemas(String nomeDoOp) {

    /** A versão das regras do OP que o portal segue: 1ª edição, 1.3. Só aqui. */
    private static final String VERSAO_DO_OP = "1.3";

    public NomesDosSistemas {
        nomeDoOp = nomeDoOp == null || nomeDoOp.isBlank() ? "OP" : nomeDoOp.strip();
        if (!nomeDoOp.endsWith(" " + VERSAO_DO_OP)) {
            nomeDoOp += " " + VERSAO_DO_OP;
        }
    }

    public String de(Sistema sistema) {
        return switch (sistema) {
            case DND_5E -> "D&D 5e";
            case OP -> nomeDoOp;
        };
    }
}
