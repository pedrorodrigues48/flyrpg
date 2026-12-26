package br.com.flyrpg.mesa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.flyrpg.comum.SaiuDaCampanha;
import br.com.flyrpg.conta.LoginsDerrubados;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.ObjectMapper;

/** A lista "na mesa agora" não pode andar para trás quando duas conexões chegam juntas. */
class MesaHandlerTest {

    private final ObjectMapper real = JsonMapper.builder().build();
    private final ObjectMapper lento = mock(ObjectMapper.class);

    /** Segura a primeira lista a ser montada, como uma JVM fria faria na primeira conexão. */
    private final CountDownLatch montandoAPrimeira = new CountDownLatch(1);
    private final CountDownLatch podeSeguir = new CountDownLatch(1);
    private final AtomicBoolean segurarAProxima = new AtomicBoolean(false);

    private final MesaHandler mesa;

    MesaHandlerTest() {
        when(lento.writeValueAsString(any())).thenAnswer(chamada -> {
            String texto = real.writeValueAsString(chamada.getArgument(0));
            if (segurarAProxima.compareAndSet(true, false)) {
                montandoAPrimeira.countDown();
                assertTrue(podeSeguir.await(5, TimeUnit.SECONDS));
            }
            return texto;
        });
        mesa = new MesaHandler(lento);
    }

    private record Conexao(WebSocketSession sessao, List<String> recebidas) {
        String ultima() {
            return recebidas.get(recebidas.size() - 1);
        }
    }

    private Conexao conexao(String nome, long usuarioId, boolean mestre) throws Exception {
        WebSocketSession sessao = mock(WebSocketSession.class);
        Map<String, Object> atributos = new HashMap<>(Map.of(EntradaNaMesa.CAMPANHA, 1L,
                EntradaNaMesa.USUARIO, usuarioId, EntradaNaMesa.NOME, nome, EntradaNaMesa.MESTRE, mestre));
        when(sessao.getAttributes()).thenReturn(atributos);
        when(sessao.isOpen()).thenReturn(true);
        List<String> recebidas = new CopyOnWriteArrayList<>();
        doAnswer(c -> recebidas.add(((TextMessage) c.getArgument(0)).getPayload()))
                .when(sessao).sendMessage(any());
        return new Conexao(sessao, recebidas);
    }

    /** Roda `primeiro` preso no meio do aviso, deixa `segundo` tentar passar na frente e solta. */
    private void comOPrimeiroLento(Runnable primeiro, Runnable segundo) throws Exception {
        segurarAProxima.set(true);
        List<Throwable> falhas = new ArrayList<>();
        Thread a = new Thread(primeiro);
        Thread b = new Thread(segundo);
        a.setUncaughtExceptionHandler((t, e) -> falhas.add(e));
        b.setUncaughtExceptionHandler((t, e) -> falhas.add(e));
        a.start();
        assertTrue(montandoAPrimeira.await(5, TimeUnit.SECONDS));
        b.start();
        b.join(500); // sem trava ele termina; com trava fica esperando o primeiro
        podeSeguir.countDown();
        a.join(5000);
        b.join(5000);
        assertEquals(List.of(), falhas);
    }

    @Test
    void quemEntraEnquantoOutroAvisoEstaAtrasadoNaoSomeDaLista() throws Exception {
        Conexao ana = conexao("Ana", 10, true);
        Conexao pedro = conexao("Pedro", 20, false);

        comOPrimeiroLento(() -> mesa.afterConnectionEstablished(ana.sessao()),
                () -> mesa.afterConnectionEstablished(pedro.sessao()));

        assertTrue(ana.ultima().contains("Pedro"), "Ana ficou com a lista velha: " + ana.ultima());
        assertTrue(pedro.ultima().contains("Pedro"), "Pedro ficou com a lista velha: " + pedro.ultima());
    }

    @Test
    void quemSaiEnquantoOutroAvisoEstaAtrasadoNaoVoltaParaALista() throws Exception {
        Conexao ana = conexao("Ana", 10, true);
        Conexao pedro = conexao("Pedro", 20, false);
        Conexao caio = conexao("Caio", 30, false);
        mesa.afterConnectionEstablished(ana.sessao());
        mesa.afterConnectionEstablished(pedro.sessao());

        comOPrimeiroLento(() -> mesa.afterConnectionEstablished(caio.sessao()),
                () -> mesa.afterConnectionClosed(pedro.sessao(), CloseStatus.NORMAL));

        assertTrue(!ana.ultima().contains("Pedro"), "Pedro saiu mas continua na lista: " + ana.ultima());
        assertTrue(ana.ultima().contains("Caio"), ana.ultima());
    }

    @Test
    void quemSaiDaCampanhaParaDeOuvirAMesa() throws Exception {
        Conexao dePedro = conexao("Pedro", 1, false);
        Conexao deBia = conexao("Bia", 2, false);
        mesa.afterConnectionEstablished(dePedro.sessao());
        mesa.afterConnectionEstablished(deBia.sessao());

        mesa.aoSairDaCampanha(new SaiuDaCampanha(99, null)); // outra campanha acabou: nada aqui
        verify(dePedro.sessao(), never()).close(any());

        mesa.aoSairDaCampanha(new SaiuDaCampanha(1, 1L));
        verify(dePedro.sessao()).close(CloseStatus.POLICY_VIOLATION);
        verify(deBia.sessao(), never()).close(any());

        mesa.aoSairDaCampanha(new SaiuDaCampanha(1, null)); // a campanha acabou: todos
        verify(deBia.sessao()).close(CloseStatus.POLICY_VIOLATION);
    }

    @Test
    void trocarASenhaFechaSoAsConexoesDaPessoa() throws Exception {
        Conexao dePedro = conexao("Pedro", 1, false);
        Conexao outraDePedro = conexao("Pedro", 1, false);
        Conexao deBia = conexao("Bia", 2, false);
        for (Conexao c : List.of(dePedro, outraDePedro, deBia)) {
            mesa.afterConnectionEstablished(c.sessao());
        }

        mesa.aoDerrubarLogins(new LoginsDerrubados(1));

        verify(dePedro.sessao()).close(CloseStatus.POLICY_VIOLATION);
        verify(outraDePedro.sessao()).close(CloseStatus.POLICY_VIOLATION);
        verify(deBia.sessao(), never()).close(any());
    }
}
