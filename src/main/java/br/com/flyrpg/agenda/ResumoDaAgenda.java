package br.com.flyrpg.agenda;

import br.com.flyrpg.agenda.dto.AgendaDto;
import br.com.flyrpg.agenda.dto.AgendaDto.Celula;
import br.com.flyrpg.agenda.dto.Horario;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Junta o que cada um marcou e diz quando a mesa pode jogar. Sem banco: só contas. */
public final class ResumoDaAgenda {

    private static final Comparator<Horario> ORDEM = Comparator
            .comparing(Horario::dia).thenComparing(Horario::periodo);

    private ResumoDaAgenda() {
    }

    /**
     * @param nomes    nome de cada membro, por usuário
     * @param marcados os horários de cada membro, por usuário (quem não marcou nada pode faltar)
     * @param euId     quem está olhando
     */
    public static AgendaDto calcular(Map<Long, String> nomes, Map<Long, List<Horario>> marcados, long euId) {
        Map<Horario, List<String>> porHorario = new TreeMap<>(ORDEM);
        nomes.forEach((usuarioId, nome) -> {
            for (Horario horario : marcados.getOrDefault(usuarioId, List.of())) {
                porHorario.computeIfAbsent(horario, h -> new ArrayList<>()).add(nome);
            }
        });
        porHorario.values().forEach(lista -> lista.sort(String.CASE_INSENSITIVE_ORDER));

        int total = nomes.size();
        List<Celula> celulas = porHorario.entrySet().stream()
                .map(e -> new Celula(e.getKey(), e.getValue(), e.getValue().size() == total)).toList();
        int maximo = porHorario.values().stream().mapToInt(List::size).max().orElse(0);
        List<Horario> melhores = porHorario.entrySet().stream()
                .filter(e -> e.getValue().size() == maximo).map(Map.Entry::getKey).toList();
        List<Horario> meus = marcados.getOrDefault(euId, List.of()).stream().sorted(ORDEM).distinct().toList();
        return new AgendaDto(meus, celulas, total, melhores);
    }

}
