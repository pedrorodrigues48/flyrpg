package br.com.flyrpg.combate;

import br.com.flyrpg.combate.dto.PedidoDeIniciativa;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.sistema.DeUmSistema;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * O que muda no combate de um sistema para outro. As condições vão pelo código, que é de cada sistema.
 * A ordem dos turnos, o registro e o desfazer são iguais para todos.
 */
public interface RegrasDoCombate extends DeUmSistema {

    /** Quebra a regra se o sistema não tem essa condição. */
    String nomeDaCondicao(String codigo);

    /** As que ficam depois de receber mais uma. */
    Set<String> receber(Set<String> atuais, String nova);

    /** A que fica no lugar da nova: em alguns sistemas, a repetida vira outra pior. */
    String vira(Set<String> atuais, String nova);

    /** Sem poder agir, um inimigo para de se concentrar. */
    boolean naoAge(Set<String> condicoes);

    /** Muda as da ficha. Quem chama confere que o personagem está na mesa. @return a magia que ele parou de manter, ou null */
    String mudarCondicoes(Personagem personagem, UnaryOperator<Set<String>> mudanca);

    /** Se ela continua mesmo quando o prazo vence, pelo estado do personagem. */
    boolean continua(Personagem personagem, String condicao);

    /** @return o nome da magia que ele mantém, ou null */
    String concentracaoDe(Personagem personagem);

    /** O mestre rola por alguém. @param personagem null se é um inimigo, ou se foi apagado */
    int rolarIniciativa(Combatente quem, Personagem personagem);

    /** O dono rola, e a mesa vê. */
    int rolarIniciativaDoDono(Personagem personagem, long donoId, PedidoDeIniciativa pedido);

    /** O que acontece sozinho quando chega a vez do personagem. @return o que contar no registro, ou null */
    String comecarTurno(Personagem personagem);

    /** Como o personagem está, para poder desfazer. */
    Map<String, Object> retratar(Personagem personagem);

    /**
     * @param deveEstar como ele ficou depois da ação que está sendo desfeita
     * @return false, sem mexer em nada, se ele já não está assim: o jogador mudou a ficha depois
     */
    boolean voltarA(Personagem personagem, Map<String, Object> deveEstar, Map<String, Object> antes);
}
