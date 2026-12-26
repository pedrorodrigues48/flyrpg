package br.com.flyrpg.mesa;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Quem está conectado em cada mesa. Só guarda gente e decide para quem mandar:
 * o envio de verdade fica com o {@link MesaHandler}, e é por isso que dá para testar sem rede.
 */
public class SalaDaMesa<S> {

    /** Alguém conectado: a sessão do WebSocket e quem é. */
    public record Presente<S>(S sessao, long usuarioId, String nome, boolean mestre) {
    }

    /** Quem aparece na lista "na mesa agora". */
    public record Aparecendo(String nome, boolean mestre) {
    }

    private final Map<Long, List<Presente<S>>> salas = new ConcurrentHashMap<>();

    // compute: criar a sala, pôr, tirar e descartar a sala vazia acontecem de uma vez só. Separados,
    // quem entrasse no instante em que o último sai iria para uma lista já jogada fora.
    public void entrar(long campanhaId, Presente<S> presente) {
        salas.compute(campanhaId, (id, sala) -> {
            List<Presente<S>> atual = sala == null ? new CopyOnWriteArrayList<>() : sala;
            atual.add(presente);
            return atual;
        });
    }

    public void sair(long campanhaId, S sessao) {
        salas.computeIfPresent(campanhaId, (id, sala) -> {
            sala.removeIf(p -> p.sessao().equals(sessao));
            return sala.isEmpty() ? null : sala;
        });
    }

    /** Para quem mandar um evento: todos, ou só o mestre quando o evento é dele. */
    public List<S> destinatarios(long campanhaId, boolean soMestre) {
        return salas.getOrDefault(campanhaId, List.of()).stream()
                .filter(p -> !soMestre || p.mestre())
                .map(Presente::sessao)
                .toList();
    }

    /** Todas as conexões de uma pessoa, em qualquer mesa. */
    public List<S> conexoesDe(long usuarioId) {
        return salas.values().stream().flatMap(List::stream)
                .filter(p -> p.usuarioId() == usuarioId).map(Presente::sessao).toList();
    }

    /** @param usuarioId de quem são as conexões nesta mesa; null para todas */
    public List<S> conexoesDe(long campanhaId, Long usuarioId) {
        return salas.getOrDefault(campanhaId, List.of()).stream()
                .filter(p -> usuarioId == null || p.usuarioId() == usuarioId).map(Presente::sessao).toList();
    }

    /** Cada pessoa uma vez só, mesmo com duas abas abertas; o mestre primeiro. */
    public List<Aparecendo> presentes(long campanhaId) {
        Map<Long, Aparecendo> porUsuario = new LinkedHashMap<>();
        for (Presente<S> p : salas.getOrDefault(campanhaId, List.of())) {
            porUsuario.putIfAbsent(p.usuarioId(), new Aparecendo(p.nome(), p.mestre()));
        }
        Collection<Aparecendo> todos = porUsuario.values();
        List<Aparecendo> ordem = new ArrayList<>(todos.stream().filter(Aparecendo::mestre).toList());
        ordem.addAll(todos.stream().filter(a -> !a.mestre()).toList());
        return ordem;
    }
}
