package br.com.flyrpg.mesa;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/** Liga o endereço /ws/mesa à mesa ao vivo. */
@Configuration
@EnableWebSocket
public class ConfiguracaoDoWebSocket implements WebSocketConfigurer {

    private final MesaHandler mesa;
    private final EntradaNaMesa entrada;

    public ConfiguracaoDoWebSocket(MesaHandler mesa, EntradaNaMesa entrada) {
        this.mesa = mesa;
        this.entrada = entrada;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registro) {
        // Sem origem liberada: só o próprio site (e o proxy do Vite, que repassa a origem) conversa com a mesa
        registro.addHandler(mesa, "/ws/mesa").addInterceptors(entrada);
    }
}
