package br.com.flyrpg.combate;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.combate.HistoricoDoCombate.Linha;
import br.com.flyrpg.combate.dto.CombateDto.CombatenteDto;
import br.com.flyrpg.combate.dto.CombateDto;
import br.com.flyrpg.combate.dto.DesfeitoDto;
import br.com.flyrpg.combate.dto.LinhaDoRegistroDto;
import br.com.flyrpg.combate.dto.PedidoDeCombate;
import br.com.flyrpg.combate.dto.PedidoDeCombatente;
import br.com.flyrpg.combate.dto.PedidoDeIniciativa;
import br.com.flyrpg.combate.dto.PedidoDeMonstroNoCombate;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.encontro.EncontroService;
import br.com.flyrpg.encontro.Inimigos;
import br.com.flyrpg.encontro.Inimigos.Inimigo;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.Personagens;
import br.com.flyrpg.sistema.PorSistema;
import br.com.flyrpg.sistema.SistemaDeRpg;
import br.com.flyrpg.sistema.Sistemas;
import br.com.flyrpg.regras.DuracaoDasCondicoes;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Turnos;
import br.com.flyrpg.regras.Turnos.Participante;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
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
    private final Personagens personagens;
    private final Sistemas sistemas;
    private final PorSistema<RegrasDoCombate> regras;
    private final ApplicationEventPublisher eventos;
    private final HistoricoDoCombate historico;

    public CombateService(CombateRepository combates, CombatenteRepository combatentes, CampanhaService campanhas,
                          EncontroService encontros, Personagens personagens, Sistemas sistemas,
                          List<RegrasDoCombate> regras, ApplicationEventPublisher eventos, HistoricoDoCombate historico) {
        this.combates = combates;
        this.combatentes = combatentes;
        this.campanhas = campanhas;
        this.encontros = encontros;
        this.personagens = personagens;
        this.sistemas = sistemas;
        this.regras = new PorSistema<>(regras);
        this.eventos = eventos;
        this.historico = historico;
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
        List<Inimigo> inimigos = pedido.encontroId() == null
                ? List.of() : encontros.inimigosDoEncontro(campanhaId, pedido.encontroId());
        Combate combate = combates.save(new Combate(campanhaId));
        historico.comecar(combate);
        adicionarInimigos(combate, inimigos);
        if (pedido.incluirGrupo()) {
            for (Personagem p : campanhas.personagensDaMesa(campanhaId)) {
                int bonus = sistemas.de(p).iniciativa(p);
                combatentes.save(Combatente.personagem(combate.getId(), p.getId(), p.getNome(), bonus));
            }
        }
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto adicionarMonstros(long campanhaId, long usuarioId, PedidoDeMonstroNoCombate pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Inimigo inimigo = encontros.daqui(campanhaId).daMesa(campanhaId, usuarioId, pedido.codigo(), pedido.monstroId());
        historico.fazer(combate, () -> {
            adicionarInimigos(combate, Collections.nCopies(pedido.quantidade(), inimigo));
            return Linha.paraTodos("Entrou no combate: " + (pedido.quantidade() > 1 ? pedido.quantidade() + "× " : "") + inimigo.nome());
        });
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto mudar(long campanhaId, long combatenteId, long usuarioId, PedidoDeCombatente pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        RegrasDoCombate daqui = regras(combate);
        Set<String> condicoes = pedido.condicoes() == null || !c.ehMonstro() ? null : new HashSet<>(pedido.condicoes());
        if (condicoes != null) {
            condicoes.forEach(daqui::nomeDaCondicao); // recusa a que não existe
        }
        historico.fazer(combate, () -> mudancas(c, pedido, condicoes, daqui));
        return avisar(combate, eu);
    }

    private static Linha mudancas(Combatente c, PedidoDeCombatente pedido, Set<String> condicoes,
                                  RegrasDoCombate daqui) {
        List<String> doMestre = new ArrayList<>();
        List<String> daMesa = new ArrayList<>();
        if (pedido.iniciativa() != null && !pedido.iniciativa().equals(c.getIniciativa())) {
            c.definirIniciativa(pedido.iniciativa());
            doMestre.add("iniciativa " + pedido.iniciativa());
            daMesa.add("iniciativa " + pedido.iniciativa());
        }
        if (pedido.pvAtual() != null && c.ehMonstro() && pedido.pvAtual() != c.getPvAtual()) {
            int antes = c.getPvAtual();
            c.definirPv(pedido.pvAtual());
            doMestre.add("PV " + antes + " → " + c.getPvAtual());
            if (c.getPvAtual() == 0) {
                daMesa.add("caiu");
            }
        }
        if (condicoes != null && !condicoes.equals(c.condicoes())) {
            c.definirCondicoes(condicoes, daqui.naoAge(condicoes));
            c.definir(c.duracoes().soDe(condicoes));
            String nomes = condicoes.isEmpty() ? "sem condições"
                    : condicoes.stream().map(daqui::nomeDaCondicao).sorted().collect(Collectors.joining(", "));
            doMestre.add(nomes);
            daMesa.add(nomes);
        }
        if (pedido.concentracao() != null && c.ehMonstro()) {
            String antes = c.getConcentracao();
            c.concentrarEm(pedido.concentracao());
            if (!Objects.equals(antes, c.getConcentracao())) {
                doMestre.add(c.getConcentracao() == null ? "parou de se concentrar em " + antes
                        : "concentrando em " + c.getConcentracao());
            }
        }
        return doMestre.isEmpty() ? null : new Linha(c.getNome() + ": " + String.join(", ", doMestre),
                daMesa.isEmpty() ? null : c.getNome() + ": " + String.join(", ", daMesa));
    }

    /** O mestre dá uma condição a quem está no combate, com prazo ou não. A do personagem vai para a ficha dele. */
    @Transactional
    public CombateDto darCondicao(long campanhaId, long combatenteId, String codigo, long usuarioId, Integer rodadas) {
        return comCondicao(campanhaId, combatenteId, usuarioId, codigo, (c, daqui) -> {
            Set<String> tinha = condicoesDe(c);
            String ficou = daqui.vira(tinha, codigo);
            c.definir(c.duracoes().com(codigo, null).com(ficou, rodadas));
            String mantinha = c.getConcentracao();
            String perdeu = trocarCondicoes(c, daqui, atuais -> daqui.receber(atuais, codigo));
            String prazo = rodadas == null ? "" : rodadas == 1 ? ", por 1 rodada" : ", por " + rodadas + " rodadas";
            String texto = c.getNome() + ": " + daqui.nomeDaCondicao(ficou) + prazo + semMagia(perdeu);
            boolean monstroPerdeu = mantinha != null && c.getConcentracao() == null; // isso a mesa não sabe
            return new Linha(monstroPerdeu ? texto + semMagia(mantinha) : texto, texto);
        });
    }

    @Transactional
    public CombateDto tirarCondicao(long campanhaId, long combatenteId, String codigo, long usuarioId) {
        return comCondicao(campanhaId, combatenteId, usuarioId, codigo, (c, daqui) -> {
            c.definir(c.duracoes().com(codigo, null));
            trocarCondicoes(c, daqui, atuais -> sem(atuais, List.of(codigo)));
            return Linha.paraTodos(c.getNome() + ": " + daqui.nomeDaCondicao(codigo) + " acabou");
        });
    }

    private CombateDto comCondicao(long campanhaId, long combatenteId, long usuarioId, String codigo,
                                   BiFunction<Combatente, RegrasDoCombate, Linha> acao) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        RegrasDoCombate daqui = regras(combate);
        daqui.nomeDaCondicao(codigo); // recusa a que não existe
        historico.fazer(combate, () -> acao.apply(c, daqui));
        return avisar(combate, eu);
    }

    private static Set<String> sem(Set<String> atuais, List<String> quais) {
        Set<String> ficam = new HashSet<>(atuais);
        quais.forEach(ficam::remove);
        return ficam;
    }

    private Set<String> condicoesDe(Combatente c) {
        return c.ehMonstro() ? c.condicoes() : marcadas(personagem(c));
    }

    private Set<String> marcadas(Personagem personagem) {
        return sistemas.de(personagem).condicoes(personagem).stream().map(SistemaDeRpg.CondicaoMarcada::codigo)
                .filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /** @return a magia que o personagem parou de manter, ou null; a do monstro só o mestre sabe */
    private String trocarCondicoes(Combatente c, RegrasDoCombate daqui, UnaryOperator<Set<String>> mudanca) {
        if (c.ehMonstro()) {
            Set<String> novas = mudanca.apply(c.condicoes());
            c.definirCondicoes(novas, daqui.naoAge(novas));
            return null;
        }
        return daqui.mudarCondicoes(personagem(c), mudanca);
    }

    private RegrasDoCombate regras(Combate combate) {
        return regras.de(campanhas.sistemaDa(combate.getCampanhaId()));
    }

    static String semMagia(String magia) {
        return magia == null ? "" : ". Perdeu a concentração em " + magia;
    }

    public Personagem personagem(Combatente c) {
        return personagemSeHouver(c)
                .orElseThrow(() -> new NaoEncontradoException("O personagem " + c.getNome() + " não existe mais"));
    }

    public Optional<Personagem> personagemSeHouver(Combatente c) {
        return personagens.porIds(c.getPersonagemId() == null ? List.of() : List.of(c.getPersonagemId())).stream().findFirst();
    }

    @Transactional
    public CombateDto tirar(long campanhaId, long combatenteId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        historico.fazer(combate, () -> {
            boolean estavaNaVez = c.getId().equals(combate.getTurnoAtualId());
            // Passa a vez antes de tirar: depois, não daria para saber quem vinha em seguida
            String vez = estavaNaVez ? ". " + passar(combate) : "";
            c.sair();
            if (c.getId().equals(combate.getTurnoAtualId())) { // só sobrava ele
                combate.passarAVez(null, combate.getRodada());
                vez = "";
            }
            return Linha.paraTodos(c.getNome() + " saiu do combate" + vez);
        });
        return avisar(combate, eu);
    }

    /** Rola para quem ainda não tem iniciativa. */
    @Transactional
    public CombateDto rolarIniciativa(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        historico.fazer(combate, () -> {
            List<Combatente> semIniciativa = noCombate(combate).stream().filter(c -> c.getIniciativa() == null).toList();
            RegrasDoCombate daqui = regras(combate);
            for (Combatente c : semIniciativa) {
                c.definirIniciativa(daqui.rolarIniciativa(c, personagemSeHouver(c).orElse(null)));
            }
            return semIniciativa.isEmpty() ? null : Linha.paraTodos("Iniciativa: " + semIniciativa.stream()
                    .map(c -> c.getNome() + " " + c.getIniciativa()).collect(Collectors.joining(", ")));
        });
        return avisar(combate, eu);
    }

    /** Alguém do combate, como o mapa precisa. "casas" e "faixa" só valem para os monstros. */
    public record NoMapa(long combatenteId, Long personagemId, String nome, int casas, FaixaDePv faixa, boolean daVez) {
    }

    /** Quem está no combate, para desenhar no mapa. Quem chama confere que a pessoa é da mesa. */
    @Transactional(readOnly = true)
    public List<NoMapa> paraOMapa(long campanhaId) {
        Inimigos daqui = encontros.daqui(campanhaId);
        return combates.findByCampanhaId(campanhaId).map(combate -> noCombate(combate).stream()
                .map(c -> new NoMapa(c.getId(), c.getPersonagemId(), c.getNome(),
                        c.getConteudoId() == null ? 1 : daqui.emUso(null, c.getConteudoId()).casas(),
                        c.ehMonstro() ? FaixaDePv.deMonstro(c.getPvAtual(), c.getPvMaximo()) : null,
                        c.getId().equals(combate.getTurnoAtualId())))
                .toList()).orElse(List.of());
    }

    /** O jogador rola a do próprio personagem. A rolagem aparece para a mesa. */
    @Transactional
    public CombateDto rolarMinhaIniciativa(long campanhaId, long usuarioId, PedidoDeIniciativa pedido) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Map<Long, Personagem> meus = personagens.paraMudar(noCombate(combate).stream().map(Combatente::getPersonagemId)
                        .filter(Objects::nonNull).toList()).stream().filter(p -> p.ehDe(usuarioId))
                .collect(Collectors.toMap(Personagem::getId, Function.identity()));
        Combatente c = noCombate(combate).stream().filter(x -> x.getPersonagemId() != null && meus.containsKey(x.getPersonagemId()))
                .findFirst().orElseThrow(() -> new NaoEncontradoException("Você não tem personagem neste combate"));
        if (c.getIniciativa() != null) {
            throw new RegraVioladaException(List.of("A iniciativa de " + c.getNome() + " já saiu: " + c.getIniciativa()));
        }
        Personagem personagem = meus.get(c.getPersonagemId());
        historico.fazer(combate, () -> {
            c.definirIniciativa(regras(combate).rolarIniciativaDoDono(personagem, usuarioId, pedido));
            return Linha.paraTodos(personagem.getNome() + " rolou a iniciativa: " + c.getIniciativa());
        });
        return avisar(combate, eu);
    }

    @Transactional(readOnly = true)
    public List<LinhaDoRegistroDto> registro(long campanhaId, long usuarioId) {
        return historico.ver(campanhaId, campanhas.membroDe(campanhaId, usuarioId).ehMestre());
    }

    /** Volta a última ação do combate: PV, condições, turno, quem entrou e quem saiu. */
    @Transactional
    public DesfeitoDto desfazer(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        HistoricoDoCombate.Desfeito desfeito = historico.desfazer(combate);
        combatentes.flush();
        return new DesfeitoDto(avisar(combate, eu), desfeito.texto(), desfeito.avisos());
    }

    @Transactional
    public CombateDto proximoTurno(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        historico.fazer(combate, () -> Linha.paraTodos(passar(combate)));
        return avisar(combate, eu);
    }

    @Transactional
    public void encerrar(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        historico.anotar(combate, Linha.paraTodos("O combate acabou"));
        combates.delete(combate);
        combates.flush();
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "combate"));
    }

    /**
     * Acaba o turno de quem estava na vez, com as condições que venciam nele, e chama o próximo.
     *
     * @return o que escrever no registro
     */
    private String passar(Combate combate) {
        int rodadaDeAntes = combate.getRodada();
        RegrasDoCombate daqui = regras(combate);
        List<Combatente> todos = noCombate(combate);
        String acabaram = todos.stream().filter(c -> c.getId().equals(combate.getTurnoAtualId())).findFirst()
                .map(c -> acabarOTurno(c, daqui)).orElse("");
        List<Participante> participantes = todos.stream()
                .map(c -> new Participante(c.getId(), c.getIniciativa(), c.ativo())).toList();
        Turnos.Vez vez = Turnos.proxima(participantes, combate.getTurnoAtualId(), combate.getRodada());
        combate.passarAVez(vez.participanteId(), vez.rodada());
        String daVez = todos.stream().filter(c -> c.getId().equals(vez.participanteId())).findFirst()
                .map(c -> "Vez de " + c.getNome() + comecarOTurno(c, daqui)).orElse("Ninguém com iniciativa para jogar");
        return acabaram + (vez.rodada() > rodadaDeAntes ? "Rodada " + vez.rodada() + ". " : "") + daVez;
    }

    /** O que acontece sozinho no começo da vez, para pôr junto do nome. */
    private String comecarOTurno(Combatente c, RegrasDoCombate daqui) {
        return personagemSeHouver(c).map(daqui::comecarTurno).map(texto -> ". " + texto).orElse("");
    }

    private String acabarOTurno(Combatente c, RegrasDoCombate daqui) {
        Personagem personagem = c.ehMonstro() ? null : personagemSeHouver(c).orElse(null);
        if (personagem == null && !c.ehMonstro()) { // apagado no meio do combate
            return "";
        }
        DuracaoDasCondicoes.FimDoTurno fim = c.duracoes().soDe(condicoesDe(c)).fimDoTurno();
        c.definir(fim.restam());
        List<String> acabaram = fim.acabaram().stream()
                .filter(x -> personagem == null || !daqui.continua(personagem, x)).toList();
        if (acabaram.isEmpty()) {
            return "";
        }
        trocarCondicoes(c, daqui, atuais -> sem(atuais, acabaram));
        return c.getNome() + ": " + acabaram.stream().map(daqui::nomeDaCondicao).collect(Collectors.joining(", ")) + " acabou. ";
    }

    public List<Combatente> noCombate(Combate combate) {
        return combatentes.findByCombateIdAndForaFalseOrderByIdAsc(combate.getId());
    }

    private void adicionarInimigos(Combate combate, List<Inimigo> inimigos) {
        List<Combatente> existentes = combatentes.findByCombateIdOrderByIdAsc(combate.getId());
        Map<String, Long> contagem = inimigos.stream().collect(Collectors.groupingBy(Inimigo::nome, Collectors.counting()));
        Map<String, Integer> jaNumerados = existentes.stream().filter(Combatente::ehMonstro)
                .collect(Collectors.toMap(c -> semNumero(c.getNome()), c -> 1, Integer::sum));
        for (Inimigo i : inimigos) {
            int antes = jaNumerados.merge(i.nome(), 1, Integer::sum) - 1;
            boolean varios = contagem.get(i.nome()) > 1 || antes > 0;
            String nome = varios ? i.nome() + " " + (antes + 1) : i.nome();
            combatentes.save(Combatente.monstro(combate.getId(), i.conteudoId(), nome, i.modificador(), i.pv(), i.defesa()));
        }
    }

    private static String semNumero(String nome) {
        return nome.replaceFirst(" \\d+$", "");
    }

    /** Para ler. Quem muda alguma coisa no combate usa {@link #paraMudar}. */
    public Combate doCampanha(long campanhaId) {
        return combates.findByCampanhaId(campanhaId).orElseThrow(CombateService::semCombate);
    }

    public Combate paraMudar(long campanhaId) {
        return combates.paraMudar(campanhaId).orElseThrow(CombateService::semCombate);
    }

    private static NaoEncontradoException semCombate() {
        return new NaoEncontradoException("Não há combate em andamento nesta campanha");
    }

    public Combatente combatente(Combate combate, long id) {
        return combatentes.findByIdAndCombateIdAndForaFalse(id, combate.getId())
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não está no combate"));
    }

    public CombateDto avisar(Combate combate, Membro eu) {
        eventos.publishEvent(EventoDaMesa.de(combate.getCampanhaId(), "combate"));
        return mostrar(combate, eu);
    }

    private CombateDto mostrar(Combate combate, Membro eu) {
        List<Combatente> todos = noCombate(combate);
        RegrasDoCombate daqui = regras(combate);
        Map<Long, Personagem> personagensDaMesa = personagens.porIds(todos.stream()
                        .map(Combatente::getPersonagemId).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(Personagem::getId, Function.identity()));
        Map<Long, Combatente> porId = todos.stream().collect(Collectors.toMap(Combatente::getId, Function.identity()));

        List<CombatenteDto> ordem = Turnos.ordenar(todos.stream()
                        .map(c -> new Participante(c.getId(), c.getIniciativa(), c.ativo())).toList()).stream()
                .map(p -> porId.get(p.id()))
                .map(c -> combatenteDto(c, personagensDaMesa.get(c.getPersonagemId()), eu, daqui))
                .toList();
        return new CombateDto(true, combate.getRodada(), combate.getTurnoAtualId(), ordem);
    }

    private CombatenteDto combatenteDto(Combatente c, Personagem personagem, Membro eu, RegrasDoCombate daqui) {
        boolean mestre = eu.ehMestre();
        if (c.ehMonstro()) {
            List<String> codigos = List.copyOf(new TreeSet<>(c.condicoes()));
            return new CombatenteDto(c.getId(), c.getNome(), "MONSTRO", null, mestre && c.getConteudoId() != null, c.getIniciativa(),
                    mestre ? c.getPvAtual() : null, mestre ? c.getPvMaximo() : null,
                    FaixaDePv.deMonstro(c.getPvAtual(), c.getPvMaximo()), mestre ? c.getClasseDeArmadura() : null,
                    codigos.stream().map(daqui::nomeDaCondicao).toList(), codigos, rodadas(c, codigos),
                    mestre ? c.getConcentracao() : null, false);
        }
        if (personagem == null) { // o personagem foi apagado: sobra só o nome
            return new CombatenteDto(c.getId(), c.getNome(), "PERSONAGEM", null, false, c.getIniciativa(), null, null,
                    FaixaDePv.CHEIO, null, List.of(), List.of(), List.of(), null, false);
        }
        SistemaDeRpg sistema = sistemas.de(personagem);
        SistemaDeRpg.Vida vida = sistema.vida(personagem);
        List<SistemaDeRpg.CondicaoMarcada> condicoes = sistema.condicoes(personagem);
        boolean veOsNumeros = mestre || personagem.ehDe(eu.getUsuarioId());
        List<String> codigos = condicoes.stream().map(SistemaDeRpg.CondicaoMarcada::codigo).filter(Objects::nonNull).toList();
        return new CombatenteDto(c.getId(), personagem.getNome(), "PERSONAGEM", personagem.getId(), false, c.getIniciativa(),
                veOsNumeros ? vida.atual() : null, veOsNumeros ? vida.maximo() : null, vida.faixa(),
                mestre ? sistema.defesa(personagem) : null,
                condicoes.stream().map(SistemaDeRpg.CondicaoMarcada::nome).toList(),
                codigos, rodadas(c, codigos), daqui.concentracaoDe(personagem), personagem.ehDe(eu.getUsuarioId()));
    }

    private static List<Integer> rodadas(Combatente c, List<String> codigos) {
        return codigos.stream().map(k -> c.duracoes().rodadas().get(k)).toList();
    }

    /** Quantas rodadas teve o combate destas horas, se houve um. Só o último fica registrado. */
    @Transactional(readOnly = true)
    public Optional<Integer> rodadasEntre(long campanhaId, Instant de, Instant ate) {
        return historico.rodadasEntre(campanhaId, de, ate);
    }
}
