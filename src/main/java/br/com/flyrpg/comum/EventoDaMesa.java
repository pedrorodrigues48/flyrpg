package br.com.flyrpg.comum;

/**
 * Algo mudou na mesa de uma campanha. A mesa ao vivo (WebSocket) avisa quem está conectado.
 *
 * @param tipo    o que mudou: "combate", "rolagem", "chat", "handout", "agenda", "mapa"...
 * @param soMestre só o mestre recebe (rolagem secreta, por exemplo)
 * @param dados   o que vai junto, já pronto para o JSON; pode ser null (o cliente busca de novo)
 */
public record EventoDaMesa(long campanhaId, String tipo, boolean soMestre, Object dados) {

    public static EventoDaMesa de(long campanhaId, String tipo) {
        return new EventoDaMesa(campanhaId, tipo, false, null);
    }
}
