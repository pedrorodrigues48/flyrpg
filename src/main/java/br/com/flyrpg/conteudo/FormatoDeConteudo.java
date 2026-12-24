package br.com.flyrpg.conteudo;

import java.util.Map;
import java.util.Set;

/**
 * O banco não confere o JSON de "dados": quem confere é o formato do tipo, usando as regras do jogo.
 * Um tipo só pode ser criado por alguém quando tem um formato.
 */
public interface FormatoDeConteudo {

    TipoDeConteudo tipo();

    /**
     * Confere o que a pessoa mandou e devolve do jeito que vai para o banco, sem campos a mais.
     *
     * @throws br.com.flyrpg.regras.dnd5e.RegraVioladaException com tudo o que está errado
     */
    Map<String, Object> conferir(String nome, Map<String, Object> dados);

    /** Os códigos das magias que os dados citam. Quem cria só pode citar as que vê: senão, leria a de outra pessoa. */
    default Set<String> magiasCitadas(Map<String, Object> dados) {
        return Set.of();
    }

    /** O que está no banco mais o que a tela precisa e é calculado (XP, peso em kg...). */
    Map<String, Object> mostrar(Map<String, Object> dados);
}
