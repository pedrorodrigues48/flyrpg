package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.Agente;
import java.time.Instant;
import java.util.List;

/** O agente inteiro em um arquivo. A campanha, as rolagens e os passos de NEX para desfazer não vão junto. */
public record ArquivoDoAgente(String formato, int versao, Dados agente) {

    public static final String FORMATO = "flyrpg-agente";
    public static final int VERSAO = 1;

    public ArquivoDoAgente(Dados agente) {
        this(FORMATO, VERSAO, agente);
    }

    /** @param retrato a imagem, em base64; null se não tem */
    public record Dados(String nome, Agente ficha, List<PaginaDoDiario> diario, byte[] retrato) {

        public Dados {
            diario = diario == null ? List.of() : diario;
        }
    }

    public record PaginaDoDiario(String titulo, String texto, Instant criadaEm, Instant mudadaEm) {
    }
}
