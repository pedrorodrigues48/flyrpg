package br.com.flyrpg.regras.op;

import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.regras.op.Agente.ItemNaMochila;
import br.com.flyrpg.regras.op.ArmaDoAgente.Uso;
import br.com.flyrpg.regras.op.FichaDoAgente.AtaqueDoAgente;
import br.com.flyrpg.regras.op.FichaDoAgente.PericiaNaFicha;
import br.com.flyrpg.regras.op.Recursos.Maximos;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Faz todas as contas da ficha de um agente. */
public final class CalculadoraDoAgente {

    private static final int DEFESA_BASE = 10;
    private static final int DT_BASE = 10;
    private static final double DESLOCAMENTO = 9;
    /** Atacar com uma arma que não sabe usar. */
    private static final int DADOS_SEM_SABER_USAR = 2;

    private final Agente agente;
    private final Livro livro;
    private final List<Efeito> efeitos;
    private final Condicoes condicoes;
    private final List<ItemDoAgente> emUso;
    private final Set<Proficiencia> proficiencias;
    private final CargaDoAgente carga;

    private CalculadoraDoAgente(Agente agente, Livro livro) {
        this.agente = agente;
        this.livro = livro;
        this.condicoes = new Condicoes(agente.condicoes());
        this.emUso = agente.itens().stream().filter(ItemNaMochila::emUso)
                .map(i -> doCatalogo(i.codigo(), livro::item)).flatMap(Optional::stream).toList();
        this.efeitos = juntarEfeitos();
        this.proficiencias = juntarProficiencias();
        this.carga = contarCarga();
    }

    public static FichaDoAgente calcular(Agente agente, Livro livro) {
        return new CalculadoraDoAgente(agente, livro).ficha();
    }

    private FichaDoAgente ficha() {
        Maximos max = new Maximos(pv(), pe(), sanidade());
        int defesa = defesa();
        Treino reflexos = agente.treinoEm(Pericia.REFLEXOS);
        Treino fortitude = agente.treinoEm(Pericia.FORTITUDE);
        Recursos recursos = agente.recursos() == null ? Recursos.cheios(max) : agente.recursos();
        return new FichaDoAgente(Nex.porcento(agente.passo()), max,
                Nex.limiteDePe(agente.passo()) + soma(Efeito.Tipo.LIMITE_DE_PE), defesa,
                reflexos == Treino.DESTREINADO ? null : defesa + bonusDaPericia(Pericia.REFLEXOS),
                fortitude == Treino.DESTREINADO ? null : bonusDaPericia(Pericia.FORTITUDE),
                deslocamento(), condicoes.resistenciaADano(),
                DT_BASE + Nex.limiteDePe(agente.passo()) + agente.atributos().presenca() + soma(Efeito.Tipo.DT_DE_RITUAL),
                testesDeAtributo(), Arrays.stream(Pericia.values()).map(this::pericia).toList(), ataques(), carga,
                Patente.com(agente.prestigio()), itensPorCategoria(), proficiencias,
                recursos.machucado(max), recursos.perturbado(max));
    }

    private int pv() {
        return Math.max(1, agente.classe().pvNoPasso(agente.passo()) + agente.atributos().vigor() * agente.passo()
                + soma(Efeito.Tipo.PV));
    }

    private int pe() {
        return Math.max(0, agente.classe().peNoPasso(agente.passo()) + agente.atributos().presenca() * agente.passo()
                + soma(Efeito.Tipo.PE));
    }

    private int sanidade() {
        int inicial = agente.classe().sanidadeInicial();
        if (tem(Efeito.Tipo.SANIDADE_PELA_METADE)) {
            inicial /= 2;
        }
        int passosQueSubiram = Math.max(0, agente.passo() - 1 - agente.vezesQueTranscendeu());
        return Math.max(1, inicial + agente.classe().sanidadePorNex() * passosQueSubiram + soma(Efeito.Tipo.SANIDADE));
    }

    private int defesa() {
        int pesada = usa(ItemDoAgente.Tipo.PROTECAO_PESADA) ? soma(Efeito.Tipo.DEFESA_COM_PROTECAO_PESADA) : 0;
        return DEFESA_BASE + agente.atributos().agilidade() + soma(Efeito.Tipo.DEFESA) + pesada
                - (carga.sobrecarregado() ? AConferir.DEFESA_DA_SOBRECARGA : 0) - condicoes.defesa();
    }

    private double deslocamento() {
        double metros = DESLOCAMENTO + soma(Efeito.Tipo.DESLOCAMENTO)
                - (carga.sobrecarregado() ? CargaDoAgente.DESLOCAMENTO_DA_SOBRECARGA : 0);
        return condicoes.deslocamento(Math.max(0, metros));
    }

    private Map<Atributo, Teste> testesDeAtributo() {
        Map<Atributo, Teste> testes = new EnumMap<>(Atributo.class);
        for (Atributo a : Atributo.values()) {
            testes.put(a, Teste.de(agente.atributos().de(a), -condicoes.dadosAMenosEm(a) - dadosDaProtecao(a), 0));
        }
        return testes;
    }

    private PericiaNaFicha pericia(Pericia pericia) {
        Treino treino = agente.treinoEm(pericia);
        int dados = -condicoes.dadosAMenosEm(pericia) - dadosDaProtecao(pericia.atributo());
        return new PericiaNaFicha(pericia, treino,
                Teste.de(agente.atributos().de(pericia.atributo()), dados, bonusDaPericia(pericia)),
                !pericia.soTreinada() || treino != Treino.DESTREINADO);
    }

    private int bonusDaPericia(Pericia pericia) {
        int bonus = agente.treinoEm(pericia).bonus();
        bonus += efeitos.stream().filter(e -> e.tipo() == Efeito.Tipo.PERICIA && pericia.name().equals(e.alvo()))
                .mapToInt(e -> e.valorNo(agente.passo())).sum();
        if (pericia.ehResistencia()) {
            bonus += soma(Efeito.Tipo.RESISTENCIAS);
        }
        boolean temAcessorio = agente.itens().stream().anyMatch(i -> i.emUso() && i.pericia() == pericia
                && doCatalogo(i.codigo(), livro::item).filter(ItemDoAgente::ajudaNumaPericia).isPresent());
        bonus += temAcessorio ? ItemDoAgente.BONUS_DO_ACESSORIO : 0;
        if (pericia.sofreComCarga()) {
            bonus -= carga.sobrecarregado() ? AConferir.PERICIA_DA_SOBRECARGA : 0;
            bonus -= usa(ItemDoAgente.Tipo.PROTECAO_PESADA) ? AConferir.PERICIA_DA_PROTECAO_PESADA : 0;
        }
        return bonus;
    }

    /** Vestir uma proteção que não sabe usar atrapalha os testes do corpo. O escudo conta como pesada. */
    private int dadosDaProtecao(Atributo atributo) {
        if (atributo != Atributo.FORCA && atributo != Atributo.AGILIDADE) {
            return 0;
        }
        boolean semSaber = usa(ItemDoAgente.Tipo.PROTECAO_LEVE) && !proficiencias.contains(Proficiencia.PROTECOES_LEVES)
                || (usa(ItemDoAgente.Tipo.PROTECAO_PESADA) || usa(ItemDoAgente.Tipo.ESCUDO))
                && !proficiencias.contains(Proficiencia.PROTECOES_PESADAS);
        return semSaber ? AConferir.DADOS_DA_PROTECAO_SEM_TREINO : 0;
    }

    private List<AtaqueDoAgente> ataques() {
        List<AtaqueDoAgente> ataques = new ArrayList<>();
        for (ItemNaMochila item : agente.itens()) {
            if (!item.emUso()) {
                continue;
            }
            doCatalogo(item.codigo(), livro::arma).ifPresent(arma -> {
                ataques.add(ataque(item.id(), item.nome(), arma, arma.dano(), false));
                if (arma.danoComDuasMaos() != null) {
                    ataques.add(ataque(item.id(), item.nome() + ", com as duas mãos", arma, arma.danoComDuasMaos(), false));
                }
                if (arma.arremesso()) {
                    ataques.add(ataque(item.id(), item.nome() + ", arremessando", arma, arma.dano(), true));
                }
            });
        }
        ataques.add(ataque(null, ArmaDoAgente.DESARMADO.nome(), ArmaDoAgente.DESARMADO, danoDesarmado(), false));
        return ataques;
    }

    private String danoDesarmado() {
        if (!agente.temPoder("artista-marcial")) {
            return ArmaDoAgente.DESARMADO.dano();
        }
        int nex = Nex.porcento(agente.passo());
        return nex >= 70 ? "1d10" : nex >= 35 ? "1d8" : "1d6";
    }

    private AtaqueDoAgente ataque(String item, String nome, ArmaDoAgente arma, String dadosDaArma, boolean arremessando) {
        boolean corpoACorpo = arma.uso() == Uso.CORPO_A_CORPO && !arremessando;
        Pericia pericia = corpoACorpo ? Pericia.LUTA : Pericia.PONTARIA;
        Atributos a = agente.atributos();
        boolean agil = arma.agil() || arma == ArmaDoAgente.DESARMADO && agente.temPoder("artista-marcial");
        // Arma ágil: quem tem mais Agilidade que Força usa ela no ataque e no dano
        int doCorpo = agil ? Math.max(a.forca(), a.agilidade()) : a.forca();
        int atributo = corpoACorpo ? doCorpo : a.agilidade();
        boolean sabe = sabeUsar(arma);
        int dados = -condicoes.dadosAMenosNoAtaque(pericia, corpoACorpo) - (sabe ? 0 : DADOS_SEM_SABER_USAR)
                - dadosDaProtecao(pericia.atributo());

        ExpressaoDeDados daArma = ExpressaoDeDados.ler(dadosDaArma);
        if (corpoACorpo && tem(Efeito.Tipo.DADO_A_MAIS_CORPO_A_CORPO) && arma != ArmaDoAgente.DESARMADO) {
            daArma = daArma.comMaisDados(1);
        }
        int bonusNoDano = corpoACorpo ? doCorpo : arremessando ? a.forca() : 0;
        bonusNoDano += switch (arma.uso()) {
            case CORPO_A_CORPO -> soma(Efeito.Tipo.DANO_CORPO_A_CORPO);
            case DISPARO -> soma(Efeito.Tipo.DANO_COM_DISPARO)
                    + (agente.temPoder("tiro-certeiro") ? a.agilidade() : 0);
            case FOGO -> soma(Efeito.Tipo.DANO_COM_FOGO);
        };
        boolean temSoqueira = agente.itens().stream().anyMatch(i -> i.emUso() && "soqueira".equals(i.codigo()));
        bonusNoDano += arma == ArmaDoAgente.DESARMADO && temSoqueira ? 1 : 0;

        int margem = Math.max(2, arma.margem() - soma(Efeito.Tipo.MARGEM_DE_AMEACA)
                - (corpoACorpo ? soma(Efeito.Tipo.MARGEM_CORPO_A_CORPO) : 0));
        return new AtaqueDoAgente(item, arma.codigo(), nome, pericia,
                Teste.de(atributo, dados, bonusDaPericia(pericia)), daArma.somando(bonusNoDano).toString(),
                daArma.vezes(arma.multiplicador()).somando(bonusNoDano).toString(), margem, arma.multiplicador(),
                arma.tipoDeDano(), arma.alcance(), sabe);
    }

    private boolean sabeUsar(ArmaDoAgente arma) {
        return proficiencias.contains(arma.proficiencia()) || arma.proficiencia() == Proficiencia.ARMAS_TATICAS
                && proficiencias.contains(arma.uso() == Uso.FOGO ? Proficiencia.ARMAS_TATICAS_DE_FOGO
                        : Proficiencia.ARMAS_TATICAS_SEM_FOGO);
    }

    private CargaDoAgente contarCarga() {
        int usada = agente.itens().stream().mapToInt(i -> i.espacos() * i.quantidade()).sum();
        int forca = agente.atributos().forca()
                + (tem(Efeito.Tipo.CARGA_COM_INTELECTO) ? agente.atributos().intelecto() : 0);
        return CargaDoAgente.de(usada, forca, soma(Efeito.Tipo.CARGA));
    }

    /** Quantos itens das categorias I a IV a pessoa leva, para comparar com o que a patente deixa. */
    private List<Integer> itensPorCategoria() {
        List<Integer> quantos = new ArrayList<>(List.of(0, 0, 0, 0));
        for (ItemNaMochila item : agente.itens()) {
            if (item.categoria() >= 1 && item.categoria() <= 4) {
                quantos.set(item.categoria() - 1, quantos.get(item.categoria() - 1) + item.quantidade());
            }
        }
        return quantos;
    }

    private List<Efeito> juntarEfeitos() {
        List<Efeito> todos = new ArrayList<>();
        doCatalogo(agente.origem(), livro::origem).ifPresent(o -> todos.addAll(o.efeitos()));
        agente.poderes().stream().map(p -> doCatalogo(p.codigo(), livro::poder)).flatMap(Optional::stream)
                .forEach(p -> todos.addAll(p.efeitos()));
        doCatalogo(agente.trilha(), livro::trilha)
                .ifPresent(t -> t.ate(agente.passo()).forEach(h -> todos.addAll(h.efeitos())));
        doCatalogo(agente.trilhaVersatil(), livro::trilha)
                .ifPresent(t -> t.ate(Nex.passo(10)).forEach(h -> todos.addAll(h.efeitos())));
        // Duas proteções não somam: vale a melhor
        emUso.stream().filter(i -> !ehProtecao(i)).forEach(i -> todos.addAll(i.efeitos()));
        emUso.stream().filter(CalculadoraDoAgente::ehProtecao)
                .max((a, b) -> Integer.compare(defesaDe(a), defesaDe(b))).ifPresent(i -> todos.addAll(i.efeitos()));
        return todos.stream().filter(Objects::nonNull).toList();
    }

    private static boolean ehProtecao(ItemDoAgente item) {
        return item.tipo() == ItemDoAgente.Tipo.PROTECAO_LEVE || item.tipo() == ItemDoAgente.Tipo.PROTECAO_PESADA;
    }

    private static int defesaDe(ItemDoAgente item) {
        return item.efeitos().stream().filter(e -> e.tipo() == Efeito.Tipo.DEFESA).mapToInt(Efeito::valor).sum();
    }

    private Set<Proficiencia> juntarProficiencias() {
        Set<Proficiencia> todas = EnumSet.copyOf(agente.classe().proficiencias());
        efeitos.stream().filter(e -> e.tipo() == Efeito.Tipo.PROFICIENCIA && e.alvo() != null)
                .forEach(e -> todas.add(Proficiencia.valueOf(e.alvo())));
        return todas;
    }

    private boolean usa(ItemDoAgente.Tipo tipo) {
        return emUso.stream().anyMatch(i -> i.tipo() == tipo);
    }

    private boolean tem(Efeito.Tipo tipo) {
        return efeitos.stream().anyMatch(e -> e.tipo() == tipo);
    }

    private int soma(Efeito.Tipo tipo) {
        return efeitos.stream().filter(e -> e.tipo() == tipo).mapToInt(e -> e.valorNo(agente.passo())).sum();
    }

    private static <T> Optional<T> doCatalogo(String codigo, java.util.function.Function<String, Optional<T>> onde) {
        return codigo == null ? Optional.empty() : onde.apply(codigo);
    }
}
