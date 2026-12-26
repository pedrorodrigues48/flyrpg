package br.com.flyrpg.mesa;

import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.SaiuDaCampanha;
import br.com.flyrpg.conta.LoginsDerrubados;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

/**
 * A mesa ao vivo. O servidor avisa; os clientes não mandam nada (escrever é por REST, onde a regra e o
 * login já estão). Cada aviso diz o que mudou e quem busca de novo o que é seu, então um jogador nunca
 * recebe o que só o mestre pode ver.
 */
@Component
public class MesaHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MesaHandler.class);
    private static final int LIMITE_DE_ENVIO_MS = 5_000;
    private static final int LIMITE_DE_BUFFER = 256 * 1024;

    private final SalaDaMesa<WebSocketSession> sala = new SalaDaMesa<>();
    private final Map<Long, Object> travasDePresenca = new ConcurrentHashMap<>();
    private final ObjectMapper json;

    public MesaHandler(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession sessao) {
        WebSocketSession segura = new ConcurrentWebSocketSessionDecorator(sessao, LIMITE_DE_ENVIO_MS, LIMITE_DE_BUFFER);
        Map<String, Object> dados = sessao.getAttributes();
        long campanhaId = (long) dados.get(EntradaNaMesa.CAMPANHA);
        dados.put("segura", segura);
        sala.entrar(campanhaId, new SalaDaMesa.Presente<>(segura, (long) dados.get(EntradaNaMesa.USUARIO),
                (String) dados.get(EntradaNaMesa.NOME), (boolean) dados.get(EntradaNaMesa.MESTRE)));
        avisarPresenca(campanhaId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession sessao, CloseStatus motivo) {
        Long campanhaId = (Long) sessao.getAttributes().get(EntradaNaMesa.CAMPANHA);
        if (campanhaId != null) {
            sala.sair(campanhaId, (WebSocketSession) sessao.getAttributes().get("segura"));
            avisarPresenca(campanhaId);
        }
    }

    /** Depois que a transação gravou: só então a mesa ouve, para não buscar o que ainda não existe. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void aoMudar(EventoDaMesa evento) {
        enviar(evento.campanhaId(), evento.soMestre(), mensagem(evento.tipo(), evento.dados()));
    }

    /** Trocou a senha ou apagou a conta: quem estava com o login antigo sai da mesa. Fechar já avisa a presença. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoDerrubarLogins(LoginsDerrubados evento) {
        fechar(sala.conexoesDe(evento.usuarioId()));
    }

    /** O mestre tirou alguém, a pessoa saiu ou a campanha acabou: sem isto, ela continuaria ouvindo a mesa. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoSairDaCampanha(SaiuDaCampanha evento) {
        fechar(sala.conexoesDe(evento.campanhaId(), evento.usuarioId()));
    }

    private static void fechar(List<WebSocketSession> conexoes) {
        for (WebSocketSession sessao : conexoes) {
            try {
                sessao.close(CloseStatus.POLICY_VIOLATION);
            } catch (IOException | RuntimeException e) {
                log.debug("Não consegui fechar uma conexão: {}", e.getMessage());
            }
        }
    }

    /**
     * Duas conexões podem chegar ao mesmo tempo, cada uma numa thread. Sem a trava, quem tirou a foto
     * da sala primeiro pode enviá-la por último e apagar a lista mais nova na tela de todos.
     * A trava é por campanha: uma mesa lenta não segura as outras.
     */
    private void avisarPresenca(long campanhaId) {
        synchronized (travasDePresenca.computeIfAbsent(campanhaId, id -> new Object())) {
            enviar(campanhaId, false, mensagem("presenca", sala.presentes(campanhaId)));
        }
    }

    private String mensagem(String tipo, Object dados) {
        return json.writeValueAsString(Map.of("tipo", tipo, "dados", dados == null ? Map.of() : dados));
    }

    private void enviar(long campanhaId, boolean soMestre, String texto) {
        for (WebSocketSession sessao : sala.destinatarios(campanhaId, soMestre)) {
            try {
                sessao.sendMessage(new TextMessage(texto));
            } catch (IOException | RuntimeException e) {
                log.debug("Não consegui avisar uma conexão da mesa {}: {}", campanhaId, e.getMessage());
            }
        }
    }
}
