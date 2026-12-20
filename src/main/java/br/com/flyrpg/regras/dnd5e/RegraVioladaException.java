package br.com.flyrpg.regras.dnd5e;

import java.util.List;

/** Uma ou mais regras do jogo não foram respeitadas. Traz todos os problemas de uma vez. */
public class RegraVioladaException extends RuntimeException {

    private final List<String> erros;

    public RegraVioladaException(List<String> erros) {
        super(String.join("; ", erros));
        this.erros = List.copyOf(erros);
    }

    public List<String> erros() {
        return erros;
    }
}
