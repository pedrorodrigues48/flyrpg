package br.com.flyrpg.mesa;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

/**
 * A porta da mesa ao vivo. O navegador não consegue mandar o cabeçalho Authorization num WebSocket,
 * então o token vem na URL: /ws/mesa?campanha=3&token=... Só entra quem tem token válido
 * e participa da campanha.
 */
@Component
public class EntradaNaMesa implements HandshakeInterceptor {

    static final String CAMPANHA = "campanhaId";
    static final String USUARIO = "usuarioId";
    static final String NOME = "nome";
    static final String MESTRE = "mestre";

    private final JwtDecoder decodificador;
    private final CampanhaService campanhas;

    public EntradaNaMesa(JwtDecoder decodificador, CampanhaService campanhas) {
        this.decodificador = decodificador;
        this.campanhas = campanhas;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest pedido, ServerHttpResponse resposta, WebSocketHandler handler,
                                   Map<String, Object> atributos) {
        if (!(pedido instanceof ServletServerHttpRequest web)) {
            return recusar(resposta, HttpStatus.BAD_REQUEST);
        }
        String token = web.getServletRequest().getParameter("token");
        String campanha = web.getServletRequest().getParameter("campanha");
        if (token == null || campanha == null) {
            return recusar(resposta, HttpStatus.UNAUTHORIZED);
        }
        try {
            Jwt jwt = decodificador.decode(token);
            long usuarioId = Long.parseLong(jwt.getSubject());
            long campanhaId = Long.parseLong(campanha);
            Membro eu = campanhas.membroDe(campanhaId, usuarioId); // 404/403 se não participa
            atributos.put(CAMPANHA, campanhaId);
            atributos.put(USUARIO, usuarioId);
            atributos.put(NOME, jwt.getClaimAsString("nome"));
            atributos.put(MESTRE, eu.ehMestre());
            return true;
        } catch (JwtException | NumberFormatException e) {
            return recusar(resposta, HttpStatus.UNAUTHORIZED);
        } catch (RuntimeException e) { // campanha que não existe ou onde a pessoa não está
            return recusar(resposta, HttpStatus.FORBIDDEN);
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest pedido, ServerHttpResponse resposta, WebSocketHandler handler,
                               Exception erro) {
    }

    private static boolean recusar(ServerHttpResponse resposta, HttpStatus status) {
        resposta.setStatusCode(status);
        return false;
    }
}
