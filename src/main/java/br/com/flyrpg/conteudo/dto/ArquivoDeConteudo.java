package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.dnd5e.Efeito;
import java.util.List;
import java.util.Map;

/** O arquivo de importar e exportar. O modelo de cada tipo está em resources/modelos. */
public record ArquivoDeConteudo(String formato, int versao, List<Peca> conteudos) {

    public static final String FORMATO = "flyrpg-conteudo";
    public static final int VERSAO = 1;

    public ArquivoDeConteudo(List<Peca> conteudos) {
        this(FORMATO, VERSAO, conteudos);
    }

    public record Peca(TipoDeConteudo tipo, String nome, String fonte, Map<String, Object> dados, List<Efeito> efeitos) {
    }
}
