package br.com.flyrpg.combate;

import br.com.flyrpg.bestiario.BestiarioService;
import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.combate.HistoricoDoCombate.Linha;
import br.com.flyrpg.combate.dto.CombateDto.CombatenteDto;
import br.com.flyrpg.combate.dto.CombateDto;
import br.com.flyrpg.combate.dto.DesfeitoDto;
import br.com.flyrpg.combate.dto.LinhaDoRegistroDto;
import br.com.flyrpg.combate.dto.PedidoDeCombate;
import br.com.flyrpg.combate.dto.PedidoDeCombatente;
import br.com.flyrpg.combate.dto.PedidoDeMonstroNoCombate;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.condicao.EstadoService;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.encontro.EncontroService;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.Personagens;
import br.com.flyrpg.sistema.SistemaDeRpg;
import br.com.flyrpg.sistema.Sistemas;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Turnos;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.DuracaoDasCondicoes;
import br.com.flyrpg.regras.dnd5e.Modificadores;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.Turnos.Participante;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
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
    private final BestiarioService bestiario;
    private final Personagens todos;
    private final PersonagemService personagens;
    private final Sistemas sistemas;
    private final FonteAleatoria fonte;
    private final ApplicationEventPublisher eventos;
    private final HistoricoDoCombate historico;
    private final EstadoService estados;
    private final RolagemService rolagens;

    public CombateService(CombateRepository combates, CombatenteRepository combatentes, CampanhaService campanhas,
                          EncontroService encontros, BestiarioService bestiario, Personagens todos,
                          PersonagemService personagens, Sistemas sistemas,
                          FonteAleatoria fonte, ApplicationEventPublisher eventos, HistoricoDoCombate historico,
                          EstadoService estados, RolagemService rolagens) {
        this.historico = historico;
        this.estados = estados;
        this.rolagens = rolagens;
        this.combates = combates;
        this.combatentes = combatentes;
        this.campanhas = campanhas;
        this.encontros = encontros;
        this.bestiario = bestiario;
        this.todos = todos;
        this.personagens = personagens;
        this.sistemas = sistemas;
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
        historico.comecar(combate);
        adicionarMonstros(combate, monstros);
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
        MonstroDto monstro = bestiario.monstro(campanhaId, usuarioId, pedido.codigo(), pedido.monstroId());
        historico.fazer(combate, () -> {
            adicionarMonstros(combate, Collections.nCopies(pedido.quantidade(), monstro));
            return Linha.paraTodos("Entrou no combate: " + (pedido.quantidade() > 1 ? pedido.quantidade() + "× " : "") + monstro.nome());
        });
        return avisar(combate, eu);
    }

    @Transactional
    public CombateDto mudar(long campanhaId, long combatenteId, long usuarioId, PedidoDeCombatente pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        Condicoes condicoes = pedido.condicoes() == null || !c.ehMonstro() ? null
                : new Condicoes(pedido.condicoes().stream().map(CombateService::condicao).collect(Collectors.toSet()), 0);
        historico.fazer(combate, () -> mudancas(c, pedido, condicoes));
        return avisar(combate, eu);
    }

    private static Linha mudancas(Combatente c, PedidoDeCombatente pedido, Condicoes condicoes) {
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
        if (condicoes != null && !condicoes.marcadas().equals(c.condicoes().marcadas())) {
            c.definirCondicoes(condicoes);
            c.definir(c.duracoes().soDe(condicoes.marcadas()));
            String nomes = condicoes.marcadas().isEmpty() ? "sem condições"
                    : condicoes.marcadas().stream().map(Condicao::nome).sorted().collect(Collectors.joining(", "));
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
        return comCondicao(campanhaId, combatenteId, usuarioId, codigo, (c, condicao) -> {
            c.definir(c.duracoes().com(condicao, rodadas));
            String mantinha = c.getConcentracao();
            String perdeu = trocarCondicoes(c, atuais -> atuais.aplicar(condicao));
            String prazo = rodadas == null ? "" : rodadas == 1 ? ", por 1 rodada" : ", por " + rodadas + " rodadas";
            String texto = c.getNome() + ": " + condicao.nome() + prazo + semMagia(perdeu);
            boolean monstroPerdeu = mantinha != null && c.getConcentracao() == null; // isso a mesa não sabe
            return new Linha(monstroPerdeu ? texto + semMagia(mantinha) : texto, texto);
        });
    }

    @Transactional
    public CombateDto tirarCondicao(long campanhaId, long combatenteId, String codigo, long usuarioId) {
        return comCondicao(campanhaId, combatenteId, usuarioId, codigo, (c, condicao) -> {
            c.definir(c.duracoes().com(condicao, null));
            trocarCondicoes(c, atuais -> atuais.remover(condicao));
            return Linha.paraTodos(c.getNome() + ": " + condicao.nome() + " acabou");
        });
    }

    private CombateDto comCondicao(long campanhaId, long combatenteId, long usuarioId, String codigo,
                                   BiFunction<Combatente, Condicao, Linha> acao) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Combatente c = combatente(combate, combatenteId);
        Condicao condicao = condicao(codigo);
        historico.fazer(combate, () -> acao.apply(c, condicao));
        return avisar(combate, eu);
    }

    /** @return a magia que o personagem parou de manter, ou null; a do monstro só o mestre sabe */
    private String trocarCondicoes(Combatente c, UnaryOperator<Condicoes> mudanca) {
        if (c.ehMonstro()) {
            c.definirCondicoes(mudanca.apply(c.condicoes()));
            return null;
        }
        return estados.mudarCondicoesNaMesa(personagem(c), mudanca);
    }

    static String semMagia(String magia) {
        return magia == null ? "" : ". Perdeu a concentração em " + magia;
    }

    PersonagemDnd5e personagem(Combatente c) {
        return personagemSeHouver(c)
                .orElseThrow(() -> new NaoEncontradoException("O personagem " + c.getNome() + " não existe mais"));
    }

    private Optional<PersonagemDnd5e> personagemSeHouver(Combatente c) {
        return todos.porIds(c.getPersonagemId() == null ? List.of() : List.of(c.getPersonagemId())).stream().findFirst()
                .map(PersonagemDnd5e::de);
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

    /** Rola 1d20 mais o modificador para quem ainda não tem iniciativa. */
    @Transactional
    public CombateDto rolarIniciativa(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        historico.fazer(combate, () -> {
            List<Combatente> semIniciativa = noCombate(combate).stream().filter(c -> c.getIniciativa() == null).toList();
            semIniciativa.forEach(c -> c.definirIniciativa(fonte.rolar(20) + c.getModificador()));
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
        return combates.findByCampanhaId(campanhaId).map(combate -> noCombate(combate).stream()
                .map(c -> new NoMapa(c.getId(), c.getPersonagemId(), c.getNome(),
                        c.getConteudoId() == null ? 1 : Monstro.casasDe(bestiario.monstroEmUso(c.getConteudoId()).tamanho()),
                        c.ehMonstro() ? FaixaDePv.deMonstro(c.getPvAtual(), c.getPvMaximo()) : null,
                        c.getId().equals(combate.getTurnoAtualId())))
                .toList()).orElse(List.of());
    }

    /** O jogador rola a do próprio personagem. A rolagem aparece para a mesa. */
    @Transactional
    public CombateDto rolarMinhaIniciativa(long campanhaId, long usuarioId, Modo modo) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Combate combate = paraMudar(campanhaId);
        Map<Long, PersonagemDnd5e> meus = personagens.paraMudar(noCombate(combate).stream().map(Combatente::getPersonagemId)
                        .filter(Objects::nonNull).toList()).stream().filter(p -> p.ehDe(usuarioId))
                .collect(Collectors.toMap(PersonagemDnd5e::getId, Function.identity()));
        Combatente c = noCombate(combate).stream().filter(x -> x.getPersonagemId() != null && meus.containsKey(x.getPersonagemId()))
                .findFirst().orElseThrow(() -> new NaoEncontradoException("Você não tem personagem neste combate"));
        if (c.getIniciativa() != null) {
            throw new RegraVioladaException(List.of("A iniciativa de " + c.getNome() + " já saiu: " + c.getIniciativa()));
        }
        PersonagemDnd5e personagem = meus.get(c.getPersonagemId());
        // Regra: a iniciativa é um teste de Destreza, então as condições pesam nela
        Modo dasCondicoes = personagem.getCondicoes().modoDeTeste();
        Modo comTudo = Condicoes.combinar(modo == Modo.VANTAGEM || dasCondicoes == Modo.VANTAGEM,
                modo == Modo.DESVANTAGEM || dasCondicoes == Modo.DESVANTAGEM);
        int bonus = personagens.calcularFicha(personagem).iniciativa();
        historico.fazer(combate, () -> {
            c.definirIniciativa(rolagens.rolar(usuarioId, personagem.getId(), "Iniciativa", Dano.somar("1d20", bonus), comTudo).total());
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
        List<Combatente> todos = noCombate(combate);
        String acabaram = todos.stream().filter(c -> c.getId().equals(combate.getTurnoAtualId())).findFirst()
                .map(this::acabarOTurno).orElse("");
        List<Participante> participantes = todos.stream()
                .map(c -> new Participante(c.getId(), c.getIniciativa(), c.ativo())).toList();
        Turnos.Vez vez = Turnos.proxima(participantes, combate.getTurnoAtualId(), combate.getRodada());
        combate.passarAVez(vez.participanteId(), vez.rodada());
        String daVez = todos.stream().filter(c -> c.getId().equals(vez.participanteId())).findFirst()
                .map(c -> "Vez de " + c.getNome()).orElse("Ninguém com iniciativa para jogar");
        return acabaram + (vez.rodada() > rodadaDeAntes ? "Rodada " + vez.rodada() + ". " : "") + daVez;
    }

    private String acabarOTurno(Combatente c) {
        PersonagemDnd5e personagem = c.ehMonstro() ? null
                : personagemSeHouver(c).orElse(null);
        if (personagem == null && !c.ehMonstro()) { // apagado no meio do combate
            return "";
        }
        Condicoes atuais = personagem == null ? c.condicoes() : personagem.getCondicoes();
        DuracaoDasCondicoes.FimDoTurno fim = c.duracoes().soDe(atuais.marcadas()).fimDoTurno();
        c.definir(fim.restam());
        // Quem está a 0 PV continua inconsciente, com ou sem o prazo da magia
        List<Condicao> acabaram = fim.acabaram().stream()
                .filter(x -> x != Condicao.INCONSCIENTE || personagem == null || !personagem.getPontosDeVida().caido()).toList();
        if (acabaram.isEmpty()) {
            return "";
        }
        trocarCondicoes(c, condicoes -> {
            for (Condicao condicao : acabaram) {
                condicoes = condicoes.remover(condicao);
            }
            return condicoes;
        });
        return c.getNome() + ": " + acabaram.stream().map(Condicao::nome).collect(Collectors.joining(", ")) + " acabou. ";
    }

    private List<Combatente> noCombate(Combate combate) {
        return combatentes.findByCombateIdAndForaFalseOrderByIdAsc(combate.getId());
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

    /** Para ler. Quem muda alguma coisa no combate usa {@link #paraMudar}. */
    Combate doCampanha(long campanhaId) {
        return combates.findByCampanhaId(campanhaId).orElseThrow(CombateService::semCombate);
    }

    Combate paraMudar(long campanhaId) {
        return combates.paraMudar(campanhaId).orElseThrow(CombateService::semCombate);
    }

    private static NaoEncontradoException semCombate() {
        return new NaoEncontradoException("Não há combate em andamento nesta campanha");
    }

    Combatente combatente(Combate combate, long id) {
        return combatentes.findByIdAndCombateIdAndForaFalse(id, combate.getId())
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não está no combate"));
    }

    private static Condicao condicao(String codigo) {
        try {
            return Condicao.valueOf(codigo);
        } catch (IllegalArgumentException e) {
            throw new RegraVioladaException(List.of("Condição desconhecida: " + codigo));
        }
    }

    CombateDto avisar(Combate combate, Membro eu) {
        eventos.publishEvent(EventoDaMesa.de(combate.getCampanhaId(), "combate"));
        return mostrar(combate, eu);
    }

    private CombateDto mostrar(Combate combate, Membro eu) {
        List<Combatente> todos = noCombate(combate);
        Map<Long, PersonagemDnd5e> personagensDaMesa = this.todos.porIds(todos.stream()
                        .map(Combatente::getPersonagemId).filter(Objects::nonNull).toList()).stream()
                .map(PersonagemDnd5e::de).collect(Collectors.toMap(PersonagemDnd5e::getId, Function.identity()));
        Map<Long, Combatente> porId = todos.stream().collect(Collectors.toMap(Combatente::getId, Function.identity()));

        List<CombatenteDto> ordem = Turnos.ordenar(todos.stream()
                        .map(c -> new Participante(c.getId(), c.getIniciativa(), c.ativo())).toList()).stream()
                .map(p -> porId.get(p.id()))
                .map(c -> combatenteDto(c, personagensDaMesa.get(c.getPersonagemId()), eu))
                .toList();
        return new CombateDto(true, combate.getRodada(), combate.getTurnoAtualId(), ordem);
    }

    private CombatenteDto combatenteDto(Combatente c, PersonagemDnd5e personagem, Membro eu) {
        boolean mestre = eu.ehMestre();
        if (c.ehMonstro()) {
            List<String> codigos = c.getCondicoes().isBlank() ? List.of() : Arrays.asList(c.getCondicoes().split(","));
            return new CombatenteDto(c.getId(), c.getNome(), "MONSTRO", null, mestre && c.getConteudoId() != null, c.getIniciativa(),
                    mestre ? c.getPvAtual() : null, mestre ? c.getPvMaximo() : null,
                    FaixaDePv.deMonstro(c.getPvAtual(), c.getPvMaximo()), mestre ? c.getClasseDeArmadura() : null,
                    codigos.stream().map(k -> Condicao.valueOf(k).nome()).toList(), codigos, rodadas(c, codigos),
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
                codigos, rodadas(c, codigos), estados.concentracaoDe(personagem), personagem.ehDe(eu.getUsuarioId()));
    }

    private static List<Integer> rodadas(Combatente c, List<String> codigos) {
        return codigos.stream().map(k -> c.duracoes().rodadas().get(Condicao.valueOf(k))).toList();
    }

    /** Quantas rodadas teve o combate destas horas, se houve um. Só o último fica registrado. */
    @Transactional(readOnly = true)
    public Optional<Integer> rodadasEntre(long campanhaId, Instant de, Instant ate) {
        return historico.rodadasEntre(campanhaId, de, ate);
    }
}
