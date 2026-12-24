package br.com.flyrpg.combate;

import br.com.flyrpg.bestiario.BestiarioService;
import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.combate.dto.CombateDto;
import br.com.flyrpg.combate.dto.CombateDto.CombatenteDto;
import br.com.flyrpg.combate.dto.PedidoDeCombate;
import br.com.flyrpg.combate.dto.PedidoDeCombatente;
import br.com.flyrpg.combate.dto.PedidoDeMonstroNoCombate;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.encontro.EncontroService;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import br.com.flyrpg.regras.dnd5e.Modificadores;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Turnos;
import br.com.flyrpg.regras.dnd5e.Turnos.Participante;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O rastreador de iniciativa: o mestre conduz, a mesa acompanha. */
@Service
public class CombateService {

    private final CombateRepository combates;
    private final CombatenteRepository combatentes;
    private final CampanhaService campanhas;
    private final EncontroService encontros;
    private final BestiarioService bestiario;
    private final PersonagemService personagens;
    private final FonteAleatoria fonte;
    private final ApplicationEventPublisher eventos;

    public CombateService(CombateRepository combates, CombatenteRepository combatentes, CampanhaService campanhas,
                          EncontroService encontros, BestiarioService bestiario, PersonagemService personagens,
                          FonteAleatoria fonte, ApplicationEventPublisher eventos) {
        this.combates = combates;
        this.combatentes = combatentes;
        this.campanhas = campanhas;
        this.encontros = encontros;
        this.bestiario = bestiario;
        this.personagens = personagens;
        this.fonte = fonte;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public CombateDto ver(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        return combates.findByCampanhaId(campanhaId).map(c -> mostrar(c, eu)).orElse(CombateDto.NENHUM);
    }

    @Transactional
    public CombateDto comecar(long campanhaId, long usuarioId, PedidoDeCombate pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        if (combates.findByCampanhaId(campanhaId).isPresent()) {
            throw new RegraVioladaException(List.of("Já existe um combate nesta campanha: encerre-o antes de começar outro"));
        }
        List<MonstroDto> monstros = pedido.encontroId() == null
                ? List.of() : encontros.monstrosDoEncontro(campanhaId, pedido.encontroId());
        Combate combate = combates.save(new Combate(campanhaId));
        adicionarMonstros(combate, monstros);
        if (pedido.incluirGrupo()) {
            for (Personagem p : doGrupo(campanhaId)) {
                int bonus = personagens.calcularFicha(p).iniciativa();
                combatentes.save(Combatente.personagem(combate.getId(), p.getId(), p.getNome(), bonus));
            }
        }
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto adicionarMonstros(long campanhaId, long usuarioId, PedidoDeMonstroNoCombate pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = doCampanha(campanhaId);
        MonstroDto monstro = bestiario.monstro(campanhaId, usuarioId, pedido.codigo(), pedido.monstroId());
        adicionarMonstros(combate, java.util.Collections.nCopies(pedido.quantidade(), monstro));
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto mudar(long campanhaId, long combatenteId, long usuarioId, PedidoDeCombatente pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = doCampanha(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        if (pedido.iniciativa() != null) {
            c.definirIniciativa(pedido.iniciativa());
        }
        if (pedido.pvAtual() != null && c.ehMonstro()) {
            c.definirPv(pedido.pvAtual());
        }
        if (pedido.condicoes() != null && c.ehMonstro()) {
            c.definirCondicoes(codigosValidos(pedido.condicoes()));
        }
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto tirar(long campanhaId, long combatenteId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = doCampanha(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        if (combatenteId == (combate.getTurnoAtualId() == null ? -1 : combate.getTurnoAtualId())) {
            // Quem estava na vez saiu: passa para o próximo antes de tirar
            combatentes.delete(c);
            combatentes.flush();
            passar(combate);
        } else {
            combatentes.delete(c);
        }
        return avisar(combate, eu);
    }

    /** Rola 1d20 mais o modificador para quem ainda não tem iniciativa. */
    @Transactional
    public CombateDto rolarIniciativa(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = doCampanha(campanhaId);
        combatentes.findByCombateIdOrderByIdAsc(combate.getId()).stream()
                .filter(c -> c.getIniciativa() == null)
                .forEach(c -> c.definirIniciativa(fonte.rolar(20) + c.getModificador()));
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto proximoTurno(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = doCampanha(campanhaId);
        passar(combate);
        return avisar(combate, eu);
    }

    @Transactional
    public void encerrar(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        combates.delete(doCampanha(campanhaId));
        combates.flush();
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "combate"));
    }

    private void passar(Combate combate) {
        List<Participante> participantes = combatentes.findByCombateIdOrderByIdAsc(combate.getId()).stream()
                .map(c -> new Participante(c.getId(), c.getIniciativa(), c.ativo())).toList();
        Turnos.Vez vez = Turnos.proxima(participantes, combate.getTurnoAtualId(), combate.getRodada());
        combate.passarAVez(vez.participanteId(), vez.rodada());
    }

    private void adicionarMonstros(Combate combate, List<MonstroDto> monstros) {
        List<Combatente> existentes = combatentes.findByCombateIdOrderByIdAsc(combate.getId());
        Map<String, Long> contagem = monstros.stream().collect(Collectors.groupingBy(MonstroDto::nome, Collectors.counting()));
        Map<String, Integer> jaNumerados = existentes.stream().filter(Combatente::ehMonstro)
                .collect(Collectors.toMap(c -> semNumero(c.getNome()), c -> 1, Integer::sum));
        for (MonstroDto m : monstros) {
            int antes = jaNumerados.merge(m.nome(), 1, Integer::sum) - 1;
            boolean varios = contagem.get(m.nome()) > 1 || antes > 0;
            String nome = varios ? m.nome() + " " + (antes + 1) : m.nome();
            int modificador = Modificadores.de(m.atributos().destreza());
            combatentes.save(Combatente.monstro(combate.getId(), m.conteudoId(), nome, modificador, m.pv(),
                    m.classeDeArmadura()));
        }
    }

    private static String semNumero(String nome) {
        return nome.replaceFirst(" \\d+$", "");
    }

    private List<Personagem> doGrupo(long campanhaId) {
        return campanhas.personagensDaMesa(campanhaId);
    }

    Combate doCampanha(long campanhaId) {
        return combates.findByCampanhaId(campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Não há combate em andamento nesta campanha"));
    }

    Combatente combatente(Combate combate, long id) {
        return combatentes.findByIdAndCombateId(id, combate.getId())
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não está no combate"));
    }

    private static String codigosValidos(List<String> codigos) {
        return codigos.stream().map(codigo -> {
            try {
                return Condicao.valueOf(codigo).name();
            } catch (IllegalArgumentException e) {
                throw new RegraVioladaException(List.of("Condição desconhecida: " + codigo));
            }
        }).distinct().collect(Collectors.joining(","));
    }

    CombateDto avisar(Combate combate, Membro eu) {
        eventos.publishEvent(EventoDaMesa.de(combate.getCampanhaId(), "combate"));
        return mostrar(combate, eu);
    }

    private CombateDto mostrar(Combate combate, Membro eu) {
        List<Combatente> todos = combatentes.findByCombateIdOrderByIdAsc(combate.getId());
        Map<Long, Personagem> personagensDaMesa = personagens.porIds(todos.stream()
                        .map(Combatente::getPersonagemId).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(Personagem::getId, Function.identity()));
        Map<Long, Combatente> porId = todos.stream().collect(Collectors.toMap(Combatente::getId, Function.identity()));

        List<CombatenteDto> ordem = Turnos.ordenar(todos.stream()
                        .map(c -> new Participante(c.getId(), c.getIniciativa(), c.ativo())).toList()).stream()
                .map(p -> porId.get(p.id()))
                .map(c -> combatenteDto(c, personagensDaMesa.get(c.getPersonagemId()), eu))
                .toList();
        return new CombateDto(true, combate.getRodada(), combate.getTurnoAtualId(), ordem);
    }

    private CombatenteDto combatenteDto(Combatente c, Personagem personagem, Membro eu) {
        boolean mestre = eu.ehMestre();
        if (c.ehMonstro()) {
            List<String> codigos = c.getCondicoes().isBlank() ? List.of() : Arrays.asList(c.getCondicoes().split(","));
            return new CombatenteDto(c.getId(), c.getNome(), "MONSTRO", null, mestre && c.getConteudoId() != null, c.getIniciativa(),
                    mestre ? c.getPvAtual() : null, mestre ? c.getPvMaximo() : null,
                    FaixaDePv.deMonstro(c.getPvAtual(), c.getPvMaximo()), mestre ? c.getClasseDeArmadura() : null,
                    codigos.stream().map(k -> Condicao.valueOf(k).nome()).toList(), codigos);
        }
        if (personagem == null) { // o personagem foi apagado: sobra só o nome
            return new CombatenteDto(c.getId(), c.getNome(), "PERSONAGEM", null, false, c.getIniciativa(), null, null,
                    FaixaDePv.CHEIO, null, List.of(), List.of());
        }
        var ficha = personagens.calcularFicha(personagem);
        var condicoes = personagem.getCondicoes();
        int maximo = condicoes.pvMaximoCom(ficha.pvMaximo());
        var pv = personagem.getPontosDeVida();
        boolean veOsNumeros = mestre || personagem.ehDe(eu.getUsuarioId());
        return new CombatenteDto(c.getId(), personagem.getNome(), "PERSONAGEM", personagem.getId(), false, c.getIniciativa(),
                veOsNumeros ? pv.atual() : null, veOsNumeros ? maximo : null, FaixaDePv.de(pv, maximo),
                mestre ? ficha.classeDeArmadura() : null, CampanhaService.nomesDasCondicoes(condicoes),
                Arrays.stream(Condicao.values()).filter(condicoes.marcadas()::contains).map(Enum::name).toList());
    }
}
