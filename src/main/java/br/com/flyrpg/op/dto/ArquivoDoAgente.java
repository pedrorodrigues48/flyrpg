package br.com.flyrpg.op.dto;

import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.op.Agente;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** O agente inteiro em um arquivo. A campanha, as rolagens e os passos de NEX para desfazer não vão junto. */
public record ArquivoDoAgente(String formato, int versao, Dados agente, List<Peca> conteudos) {

    public static final String FORMATO = "flyrpg-agente";
    public static final int VERSAO = 1;

    public ArquivoDoAgente(Dados agente, List<Peca> conteudos) {
        this(FORMATO, VERSAO, agente, conteudos);
    }

    /** O que ele usa e alguém criou, com o código por onde a ficha cita: sem isso, o arquivo não abriria em outra conta. */
    public record Peca(TipoDeConteudo tipo, String codigo, String nome, String fonte, Map<String, Object> dados) {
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
