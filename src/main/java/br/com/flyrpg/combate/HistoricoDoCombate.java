package br.com.flyrpg.combate;

import br.com.flyrpg.combate.RetratoDoCombate.DoCombatente;
import br.com.flyrpg.combate.RetratoDoCombate.DoPersonagem;
import br.com.flyrpg.combate.dto.LinhaDoRegistroDto;
import br.com.flyrpg.condicao.EstadoService;
import br.com.flyrpg.condicao.RetratoDoEstado;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

/** O registro do combate: cada ação deixa uma linha e um retrato de como estava, para poder desfazer. */
@Component
class HistoricoDoCombate {

    private static final int LINHAS = 100;

    /**
     * O que escrever de uma ação.
     *
     * @param daMesa o mesmo, sem os números que só o mestre vê; null quando a mesa não deve saber
     */
    record Linha(String doMestre, String daMesa) {

        static Linha paraTodos(String texto) {
            return new Linha(texto, texto);
        }

        static Linha soDoMestre(String texto) {
            return new Linha(texto, null);
        }
    }

    private final RegistroDoCombateRepository registros;
    private final CombatenteRepository combatentes;
    private final PersonagemService personagens;
    private final EstadoService estados;

    HistoricoDoCombate(RegistroDoCombateRepository registros, CombatenteRepository combatentes,
                       PersonagemService personagens, EstadoService estados) {
        this.registros = registros;
        this.combatentes = combatentes;
        this.personagens = personagens;
        this.estados = estados;
    }

    /** O registro do combate anterior some: fica só o do último. */
    void comecar(Combate combate) {
        registros.deleteByCampanhaId(combate.getCampanhaId());
        anotar(combate, Linha.paraTodos("O combate começou"));
    }

    /** Uma linha que não dá para desfazer. */
    void anotar(Combate combate, Linha linha) {
        registros.save(new RegistroDoCombate(combate, linha.doMestre(), linha.daMesa(), null));
    }

    /** Faz a ação e guarda como estava antes dela. Se ela devolver null, nada mudou e não vira linha. */
    void fazer(Combate combate, Supplier<Linha> acao) {
        int rodada = combate.getRodada();
        Long turno = combate.getTurnoAtualId();
        List<DoCombatente> antes = todos(combate).stream().map(HistoricoDoCombate::retratar).toList();
        List<PersonagemDnd5e> grupo = personagensDe(combate);
        Map<Long, RetratoDoEstado> estadoAntes = grupo.stream().collect(Collectors.toMap(PersonagemDnd5e::getId, estados::retratar));

        Linha linha = acao.get();
        if (linha == null) {
            return;
        }
        List<DoPersonagem> mudaram = grupo.stream()
                .map(p -> new DoPersonagem(p.getId(), p.getNome(), estadoAntes.get(p.getId()), estados.retratar(p)))
                .filter(p -> !p.antes().equals(p.depois())).toList();
        registros.save(new RegistroDoCombate(combate, linha.doMestre(), linha.daMesa(),
                new RetratoDoCombate(rodada, turno, antes, mudaram)));
    }

    /** O que ficou de fora do último desfazer, com o motivo. */
    record Desfeito(String texto, List<String> avisos) {
    }

    Desfeito desfazer(Combate combate) {
        RegistroDoCombate ultimo = registros.findFirstByCombateIdOrderByIdDesc(combate.getId())
                .filter(r -> r.getAntes() != null)
                .orElseThrow(() -> new RegraVioladaException(List.of("Não há mais nada para desfazer neste combate")));
        RetratoDoCombate antes = ultimo.getAntes();
        combate.passarAVez(antes.turnoAtualId(), antes.rodada());
        Map<Long, DoCombatente> porId = antes.combatentes().stream()
                .collect(Collectors.toMap(DoCombatente::id, Function.identity()));
        for (Combatente c : todos(combate)) {
            DoCombatente retrato = porId.get(c.getId());
            if (retrato == null) { // entrou com a ação que está sendo desfeita
                combatentes.delete(c);
            } else {
                c.voltarA(retrato);
            }
        }
        List<String> avisos = new ArrayList<>();
        Map<Long, PersonagemDnd5e> grupo = personagensDe(combate).stream()
                .collect(Collectors.toMap(PersonagemDnd5e::getId, Function.identity()));
        for (DoPersonagem mudou : antes.personagens()) {
            PersonagemDnd5e personagem = grupo.get(mudou.id());
            if (personagem != null && !estados.voltarA(personagem, mudou.depois(), mudou.antes())) {
                avisos.add(personagem.getNome() + " mudou a ficha depois disso: acerte o PV e as condições nela");
            }
        }
        registros.delete(ultimo);
        return new Desfeito(ultimo.getTextoDoMestre(), avisos);
    }

    Optional<Integer> rodadasEntre(long campanhaId, Instant de, Instant ate) {
        return registros.findFirstByCampanhaIdAndCriadoEmBetweenOrderByRodadaDesc(campanhaId, de, ate)
                .map(RegistroDoCombate::getRodada);
    }

    List<LinhaDoRegistroDto> ver(long campanhaId, boolean mestre) {
        Limit limite = Limit.of(LINHAS);
        List<RegistroDoCombate> linhas = mestre ? registros.findByCampanhaIdOrderByIdDesc(campanhaId, limite)
                : registros.findByCampanhaIdAndTextoDaMesaIsNotNullOrderByIdDesc(campanhaId, limite);
        return linhas.stream().map(r -> new LinhaDoRegistroDto(r.getId(), r.getRodada(),
                mestre ? r.getTextoDoMestre() : r.getTextoDaMesa(), mestre && r.getTextoDaMesa() == null,
                mestre && r.getAntes() != null, r.getCriadoEm())).toList();
    }

    private List<Combatente> todos(Combate combate) {
        return combatentes.findByCombateIdOrderByIdAsc(combate.getId());
    }

    private List<PersonagemDnd5e> personagensDe(Combate combate) {
        return personagens.paraMudar(todos(combate).stream().map(Combatente::getPersonagemId).filter(Objects::nonNull).toList());
    }

    private static DoCombatente retratar(Combatente c) {
        return new DoCombatente(c.getId(), c.getIniciativa(), c.getPvAtual(), c.getCondicoes(), c.getConcentracao(),
                c.duracoes().rodadas(), c.isFora());
    }
}
