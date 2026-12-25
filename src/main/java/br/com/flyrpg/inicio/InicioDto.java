package br.com.flyrpg.inicio;

import br.com.flyrpg.campanha.Papel;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import java.time.Instant;
import java.util.List;

/**
 * O que a primeira tela mostra além da lista de personagens.
 *
 * @param personagens um por personagem de quem pediu, na ordem da lista
 * @param continuar   a campanha com a sessão mais próxima; null para quem não está em nenhuma
 */
public record InicioDto(List<Cartao> personagens, Continuar continuar) {

    /** @param campanhas onde ele joga, a mais nova primeiro */
    public record Cartao(long personagemId, int pvMaximo, FaixaDePv faixa, boolean temRetrato, List<Mesa> campanhas) {
    }

    public record Mesa(long id, String nome) {
    }

    /**
     * @param personagem com quem a pessoa joga ali; null para o mestre ou para quem não escolheu
     * @param proxima    a próxima sessão marcada; null se não há
     */
    public record Continuar(long campanhaId, String nome, Sistema sistema, Papel meuPapel, String personagem,
                            Proxima proxima) {
    }

    public record Proxima(long id, String titulo, Instant agendadaPara) {
    }
}
