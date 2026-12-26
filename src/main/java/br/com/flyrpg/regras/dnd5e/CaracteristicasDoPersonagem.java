package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Caracteristica.DanoExtra;
import br.com.flyrpg.regras.dnd5e.Caracteristica.Escolha;
import br.com.flyrpg.regras.dnd5e.Caracteristica.FiltroDeMagia;
import br.com.flyrpg.regras.dnd5e.Caracteristica.Opcao;
import br.com.flyrpg.regras.dnd5e.Caracteristica.TipoDeEscolha;
import br.com.flyrpg.regras.dnd5e.Caracteristica.Usos;
import br.com.flyrpg.regras.dnd5e.Efeito.DescansoQueDevolve;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Tudo o que o personagem ganhou das classes e subclasses, com o que ele escolheu e gastou. Imutável.
 */
public final class CaracteristicasDoPersonagem {

    /** A origem dos talentos. */
    public static final String TALENTOS = "talento";
    /** O que a raça e o antecedente criados por alguém fazem. */
    public static final String RACA = "raca";
    public static final String ANTECEDENTE = "antecedente";
    /** O ladino pode dobrar a proficiência com elas no lugar de uma perícia. */
    public static final String FERRAMENTAS_DE_LADRAO = "ferramentas-de-ladrao";

    public static final CaracteristicasDoPersonagem NENHUMA =
            new CaracteristicasDoPersonagem(List.of(), Estado.NOVO, true);

    /**
     * De onde vêm: uma classe ou uma subclasse.
     *
     * @param nivel      o nível do personagem nessa classe
     * @param daClasse   se é da própria classe, e não de algo que a pessoa escolheu
     * @param magias     nível → as magias que a subclasse dá
     * @param soNaLista  as magias só entram na lista de onde se escolhe
     */
    public record Origem(String codigo, String nome, String classe, int nivel, boolean daClasse,
                         List<Caracteristica> caracteristicas, Map<Integer, List<String>> magias, boolean soNaLista) {

        public static Origem de(GuiaDaClasse guia, int nivel) {
            return new Origem(guia.codigo(), guia.nome(), guia.codigo(), nivel, true, guia.caracteristicas(), Map.of(), false);
        }

        public static Origem de(Subclasse s, int nivel) {
            return new Origem(s.codigo(), s.nome(), s.classe(), nivel, false, s.caracteristicas(), s.magias(), s.soNaLista());
        }

        /** Os talentos, a raça e o antecedente: não são de nenhuma classe e contam o nível do personagem inteiro. */
        public static Origem semClasse(String codigo, List<Caracteristica> caracteristicas, int nivel) {
            return new Origem(codigo, codigo, codigo, nivel, false, caracteristicas, Map.of(), false);
        }

        private Set<String> magiasDoNivel() {
            Set<String> codigos = new LinkedHashSet<>();
            magias.forEach((minimo, lista) -> {
                if (minimo <= nivel) {
                    codigos.addAll(lista);
                }
            });
            return codigos;
        }
    }

    /** O que fica guardado, pela chave da característica. */
    public record Estado(Map<String, List<String>> escolhas, Map<String, Integer> gastos, Set<String> ativas) {

        public static final Estado NOVO = new Estado(Map.of(), Map.of(), Set.of());

        public Estado {
            escolhas = Map.copyOf(escolhas);
            gastos = Map.copyOf(gastos);
            ativas = Set.copyOf(ativas);
        }
    }

    /** Uma característica que o personagem já tem. */
    public record Ganha(Origem origem, Caracteristica caracteristica, List<String> escolhidas) {

        public String chave() {
            return origem.codigo() + "/" + caracteristica.codigo();
        }

        /** Quantas opções ainda faltam escolher. */
        public int faltam() {
            Escolha escolha = caracteristica.escolha();
            if (escolha == null) {
                return 0;
            }
            // Uma opção que o criador da subclasse apagou não conta como escolhida
            int feitas = escolha.tipo() == TipoDeEscolha.OPCAO ? opcoesEscolhidas().size() : escolhidas.size();
            return Math.max(0, escolha.quantasNo(origem.nivel()) - feitas);
        }

        public List<Opcao> opcoesEscolhidas() {
            Escolha escolha = caracteristica.escolha();
            return escolha == null ? List.of() : escolhidas.stream().map(escolha::opcao).flatMap(Optional::stream).toList();
        }
    }

    /**
     * Algo com contador: a característica ou uma opção escolhida nela.
     *
     * @param magia a magia que este uso conjura (Arcano Místico), ou null
     */
    public record Contador(String chave, String nome, int total, int gastos, boolean emPontos,
                           DescansoQueDevolve descanso, boolean ativavel, boolean ativa, String magia) {

        public boolean semLimite() {
            return total == Usos.SEM_LIMITE;
        }

        public int restantes() {
            return semLimite() ? Integer.MAX_VALUE : Math.max(0, total - gastos);
        }
    }

    /** Dados a mais que valem para algum ataque. */
    public record Extra(String chave, String nome, DanoExtra regra, String dados) {
    }

    private record Parte(String chave, Origem origem, Concede concede, boolean ativavel, boolean escolhida) {
    }

    private static final String CANALIZAR = "/canalizar-divindade";

    private final List<Origem> origens;
    private final List<Ganha> ganhas;
    private final Estado estado;
    private final boolean naConta;

    /** @param naConta se o que a classe dá sozinha entra nos números (personagem antigo: só depois que a pessoa aceita) */
    public CaracteristicasDoPersonagem(List<Origem> origens, Estado estado, boolean naConta) {
        this.origens = List.copyOf(origens);
        this.estado = estado;
        this.naConta = naConta;
        Set<String> escolhidas = new HashSet<>();
        estado.escolhas().values().forEach(escolhidas::addAll);
        this.ganhas = origens.stream().flatMap(origem -> origem.caracteristicas().stream()
                .filter(c -> c.nivel() <= origem.nivel())
                .filter(c -> c.exige() == null || escolhidas.contains(c.exige()))
                .map(c -> new Ganha(origem, c, estado.escolhas().getOrDefault(origem.codigo() + "/" + c.codigo(), List.of()))))
                .toList();
    }

    public List<Origem> origens() {
        return origens;
    }

    public List<Ganha> ganhas() {
        return ganhas;
    }

    public Estado estado() {
        return estado;
    }

    // ---------- O que entra na ficha ----------

    private Stream<Parte> partes() {
        return ganhas.stream().flatMap(g -> Stream.concat(
                Stream.of(new Parte(g.chave(), g.origem(), g.caracteristica(), g.caracteristica().ativavel(), !g.origem().daClasse())),
                g.opcoesEscolhidas().stream().map(o -> new Parte(g.chave() + "/" + o.codigo(), g.origem(), o, false, true))));
    }

    private List<Efeito> efeitosDe(Parte parte, Armadura armadura, boolean escudo) {
        Concede concede = parte.concede();
        if (concede.condicao() != null && !concede.condicao().vale(armadura, escudo)) {
            return List.of();
        }
        int nivel = parte.origem().nivel();
        return concede.efeitos().stream().filter(f -> f.nivel() <= nivel)
                .max(java.util.Comparator.comparingInt(Caracteristica.Faixa::nivel))
                .map(f -> f.efeitos().stream().map(e -> porNivelDaClasse(e, nivel)).toList()).orElse(List.of());
    }

    /** O "por nível" de uma classe conta só os níveis dela, não os do personagem inteiro. */
    private static Efeito porNivelDaClasse(Efeito e, int nivel) {
        return e.tipo() == TipoDeEfeito.PV_POR_NIVEL ? new Efeito(TipoDeEfeito.PV, null, e.valor() * nivel) : e;
    }

    public List<Efeito> efeitos(Armadura armadura, boolean escudo) {
        List<Efeito> efeitos = new ArrayList<>();
        partes().filter(p -> !p.ativavel() || estado.ativas().contains(p.chave()))
                .filter(p -> naConta || p.escolhida() || p.ativavel())
                .forEach(p -> efeitos.addAll(efeitosDe(p, armadura, escudo)));
        for (Ganha g : ganhas) {
            if (tipoDaEscolha(g) == TipoDeEscolha.PERICIA) {
                g.escolhidas().forEach(p -> efeitos.add(new Efeito(TipoDeEfeito.PROFICIENCIA_EM_PERICIA, p, null)));
            }
        }
        return List.copyOf(efeitos);
    }

    /** O que a classe já dá mas ainda não entrou nos números deste personagem antigo. */
    public List<String> foraDaConta() {
        return naConta ? List.of() : partes().filter(p -> !p.ativavel() && !p.escolhida())
                .filter(p -> p.concede().efeitos().stream().anyMatch(f -> f.nivel() <= p.origem().nivel())
                        || (p.concede().danoExtra() != null && p.concede().danoExtra().sempre()))
                .map(p -> p.concede().nome()).distinct().toList();
    }

    public Set<Pericia> especialidades() {
        Set<Pericia> especialidades = new HashSet<>();
        ganhas.stream().filter(g -> tipoDaEscolha(g) == TipoDeEscolha.ESPECIALIZACAO)
                .forEach(g -> g.escolhidas().forEach(p -> pericia(p).ifPresent(especialidades::add)));
        return especialidades;
    }

    public List<Extra> danosExtras() {
        return partes().filter(p -> p.concede().danoExtra() != null)
                .filter(p -> naConta || p.escolhida() || !p.concede().danoExtra().sempre())
                .flatMap(p -> Caracteristica.naFaixa(p.concede().danoExtra().dados(), p.origem().nivel()).stream()
                        .map(dados -> new Extra(p.chave(), p.concede().nome(), p.concede().danoExtra(), dados)))
                .toList();
    }

    // ---------- Magias ----------

    /** As que estão sempre preparadas nesta classe, sem contar no limite. */
    public Set<String> magiasSempre(String classe) {
        Set<String> magias = new LinkedHashSet<>();
        origens.stream().filter(o -> o.classe().equals(classe) && !o.soNaLista()).forEach(o -> magias.addAll(o.magiasDoNivel()));
        partes().filter(p -> p.origem().classe().equals(classe)).forEach(p -> p.concede().magias().forEach((nivel, codigos) -> {
            if (nivel <= p.origem().nivel()) {
                magias.addAll(codigos);
            }
        }));
        escolhasDeMagia(classe).filter(g -> !g.caracteristica().escolha().magia().arcano())
                .forEach(g -> magias.addAll(g.escolhidas()));
        return magias;
    }

    /** Tudo isso junto, para o Conjurador. */
    public MagiasConcedidas magias(String classe) {
        Set<String> naLista = new LinkedHashSet<>();
        origens.stream().filter(o -> o.classe().equals(classe) && o.soNaLista()).forEach(o -> naLista.addAll(o.magiasDoNivel()));
        return new MagiasConcedidas(magiasSempre(classe), magiasSemEspaco(classe), naLista, ocupadasNoLimite(classe));
    }

    /** As que se conjuram sem gastar espaço: as invocações à vontade e os arcanos. */
    public Set<String> magiasSemEspaco(String classe) {
        Set<String> magias = new LinkedHashSet<>();
        partes().filter(p -> p.origem().classe().equals(classe)).forEach(p -> magias.addAll(p.concede().aVontade()));
        escolhasDeMagia(classe).filter(g -> g.caracteristica().escolha().magia().arcano())
                .forEach(g -> magias.addAll(g.escolhidas()));
        return magias;
    }

    /** O contador que esta magia gasta ao ser conjurada: um arcano, ou uma invocação que só dá um uso por descanso. */
    public Optional<String> contadorDaMagia(String classe, String magia) {
        Optional<String> arcano = escolhasDeMagia(classe)
                .filter(g -> g.caracteristica().escolha().magia().arcano() && g.escolhidas().contains(magia))
                .map(g -> g.chave() + "/" + magia).findFirst();
        return arcano.isPresent() ? arcano : partes()
                .filter(p -> p.escolhida() && p.origem().classe().equals(classe) && p.concede().usos() != null)
                .filter(p -> p.concede().magias().values().stream().anyMatch(m -> m.contains(magia)))
                .map(Parte::chave).findFirst();
    }

    /** Quantas das magias conhecidas já estão ocupadas por escolhas daqui. */
    public int ocupadasNoLimite(String classe) {
        return escolhasDeMagia(classe).filter(g -> g.caracteristica().escolha().magia().contaNoLimite())
                .mapToInt(g -> g.escolhidas().size()).sum();
    }

    private Stream<Ganha> escolhasDeMagia(String classe) {
        return ganhas.stream().filter(g -> g.origem().classe().equals(classe) && tipoDaEscolha(g) == TipoDeEscolha.MAGIA);
    }

    // ---------- Escolher ----------

    private static TipoDeEscolha tipoDaEscolha(Ganha g) {
        return g.caracteristica().escolha() == null ? null : g.caracteristica().escolha().tipo();
    }

    private static Optional<Pericia> pericia(String codigo) {
        return Stream.of(Pericia.values()).filter(p -> p.name().equals(codigo)).findFirst();
    }

    /**
     * Troca o que foi escolhido em uma característica. Pode escolher menos do que dá; nunca mais.
     *
     * @param proficientes      as perícias em que já tem proficiência
     * @param magias            as magias do pedido que a pessoa pode ver
     * @param circuloMaisAlto   o maior círculo que conjura nessa classe
     */
    public CaracteristicasDoPersonagem escolher(String chave, List<String> opcoes, Set<Pericia> proficientes,
                                                Map<String, Magia> magias, int circuloMaisAlto) {
        Ganha alvo = ganha(chave);
        Escolha escolha = alvo.caracteristica().escolha();
        if (escolha == null) {
            throw new RegraVioladaException(List.of(alvo.caracteristica().nome() + " não tem nada para escolher"));
        }
        List<String> erros = new ArrayList<>();
        int maximo = escolha.quantasNo(alvo.origem().nivel());
        if (opcoes.size() > maximo) {
            erros.add("Dá para escolher até " + maximo + " em " + alvo.caracteristica().nome());
        }
        if (new HashSet<>(opcoes).size() < opcoes.size()) {
            erros.add("A mesma opção veio duas vezes");
        }
        switch (escolha.tipo()) {
            case OPCAO -> conferirOpcoes(alvo, opcoes, erros);
            case PERICIA, ESPECIALIZACAO -> conferirPericias(alvo, opcoes, proficientes, erros);
            case MAGIA -> conferirMagias(alvo, opcoes, magias, circuloMaisAlto, erros);
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        Map<String, List<String>> novas = new HashMap<>(estado.escolhas());
        novas.put(chave, List.copyOf(opcoes));
        return com(new Estado(novas, estado.gastos(), estado.ativas()));
    }

    private void conferirOpcoes(Ganha alvo, List<String> opcoes, List<String> erros) {
        for (String codigo : opcoes) {
            Optional<Opcao> achada = alvo.caracteristica().escolha().opcao(codigo);
            if (achada.isEmpty()) {
                erros.add("Essa opção não existe: " + codigo);
                continue;
            }
            motivoParaNaoPoder(alvo, achada.get()).ifPresent(erros::add);
        }
    }

    /** Por que esta opção não pode ser escolhida agora; vazio se pode. */
    public Optional<String> motivoParaNaoPoder(Ganha alvo, Opcao opcao) {
        if (opcao.nivelMinimo() > alvo.origem().nivel()) {
            return Optional.of(opcao.nome() + " pede o " + opcao.nivelMinimo() + "º nível");
        }
        if (opcao.exige() != null && estado.escolhas().values().stream().noneMatch(e -> e.contains(opcao.exige()))) {
            return Optional.of(opcao.nome() + " pede " + nomeDaOpcao(opcao.exige()));
        }
        boolean emOutra = ganhas.stream().filter(g -> !g.chave().equals(alvo.chave()) && tipoDaEscolha(g) == TipoDeEscolha.OPCAO)
                .filter(g -> g.origem().classe().equals(alvo.origem().classe()))
                .anyMatch(g -> g.escolhidas().contains(opcao.codigo()));
        return emOutra ? Optional.of(opcao.nome() + " já foi escolhida em outra característica") : Optional.empty();
    }

    private String nomeDaOpcao(String codigo) {
        return ganhas.stream().map(g -> g.caracteristica().escolha()).filter(java.util.Objects::nonNull)
                .flatMap(e -> e.opcao(codigo).stream()).map(Opcao::nome).findFirst().orElse(codigo);
    }

    /** Regra: a Especialização do Ladino aceita as ferramentas de ladrão. */
    public boolean aceitaFerramentas(Ganha alvo) {
        return tipoDaEscolha(alvo) == TipoDeEscolha.ESPECIALIZACAO && alvo.origem().classe().equals("ladino");
    }

    public boolean especialistaComFerramentasDeLadrao() {
        return ganhas.stream().anyMatch(g -> aceitaFerramentas(g) && g.escolhidas().contains(FERRAMENTAS_DE_LADRAO));
    }

    /** Se a outra característica já dobra as ferramentas de ladrão. */
    public Optional<String> motivoParaNaoPoderFerramentas(Ganha alvo) {
        return ganhas.stream().anyMatch(g -> !g.chave().equals(alvo.chave()) && g.escolhidas().contains(FERRAMENTAS_DE_LADRAO))
                ? Optional.of("Você já tem especialização com ferramentas de ladrão") : Optional.empty();
    }

    private void conferirPericias(Ganha alvo, List<String> opcoes, Set<Pericia> proficientes, List<String> erros) {
        for (String codigo : opcoes) {
            if (codigo.equals(FERRAMENTAS_DE_LADRAO) && aceitaFerramentas(alvo)) {
                motivoParaNaoPoderFerramentas(alvo).ifPresent(erros::add);
                continue;
            }
            pericia(codigo).ifPresentOrElse(p -> motivoParaNaoPoder(alvo, p, proficientes).ifPresent(erros::add),
                    () -> erros.add("Essa perícia não existe: " + codigo));
        }
    }

    public Optional<String> motivoParaNaoPoder(Ganha alvo, Pericia pericia, Set<Pericia> proficientes) {
        boolean tem = proficientes.contains(pericia);
        if (tipoDaEscolha(alvo) == TipoDeEscolha.ESPECIALIZACAO) {
            boolean jaDobra = ganhas.stream().filter(g -> !g.chave().equals(alvo.chave()))
                    .anyMatch(g -> tipoDaEscolha(g) == TipoDeEscolha.ESPECIALIZACAO && g.escolhidas().contains(pericia.name()));
            return !tem ? Optional.of("A especialização pede proficiência em " + pericia.nome())
                    : jaDobra ? Optional.of("Você já tem especialização em " + pericia.nome()) : Optional.empty();
        }
        return tem && !alvo.escolhidas().contains(pericia.name())
                ? Optional.of("Você já tem proficiência em " + pericia.nome()) : Optional.empty();
    }

    private void conferirMagias(Ganha alvo, List<String> opcoes, Map<String, Magia> magias, int circuloMaisAlto,
                                       List<String> erros) {
        boolean arcano = alvo.caracteristica().escolha().magia().arcano();
        Set<Integer> circulos = new HashSet<>();
        for (String codigo : opcoes) {
            Magia magia = magias.get(codigo);
            if (magia == null) {
                erros.add("Magia não existe: " + codigo);
                continue;
            }
            motivoParaNaoPoder(alvo, magia, circuloMaisAlto).ifPresent(erros::add);
            if (arcano && !circulos.add(magia.circulo())) {
                erros.add("Só dá para ter um arcano de " + magia.circulo() + "º círculo");
            }
        }
    }

    public Optional<String> motivoParaNaoPoder(Ganha alvo, Magia magia, int circuloMaisAlto) {
        FiltroDeMagia filtro = alvo.caracteristica().escolha().magia();
        if (!filtro.qualquerClasse() && !magia.daClasse(alvo.origem().classe())) {
            return Optional.of(magia.nome() + " não está na lista de magias da classe");
        }
        if (filtro.arcano()) {
            // Regra: 6º círculo no 11º nível, 7º no 13º, 8º no 15º e 9º no 17º, uma magia de cada
            int maior = 5 + alvo.caracteristica().escolha().quantasNo(alvo.origem().nivel());
            return magia.circulo() >= 6 && magia.circulo() <= maior ? Optional.empty() : Optional.of(
                    magia.nome() + " é de " + magia.circulo() + "º círculo; o arcano vai do 6º ao " + maior + "º");
        }
        if (filtro.soTruques() && !magia.truque()) {
            return Optional.of(magia.nome() + " não é truque");
        }
        return magia.circulo() <= circuloMaisAlto ? Optional.empty() : Optional.of(
                magia.nome() + " é de " + magia.circulo() + "º círculo; o máximo é " + circuloMaisAlto + "º");
    }

    // ---------- Contadores ----------

    public List<Contador> contadores(Atributos atributos) {
        List<Contador> todos = todosOsContadores(atributos);
        // Regra: Canalizar Divindade de duas classes não soma os usos; vale a que dá mais
        Optional<Contador> canalizar = todos.stream().filter(c -> c.chave().endsWith(CANALIZAR))
                .reduce((a, b) -> b.total() > a.total() ? b : a);
        return todos.stream().filter(c -> !c.chave().endsWith(CANALIZAR) || c == canalizar.orElseThrow()).toList();
    }

    private List<Contador> todosOsContadores(Atributos atributos) {
        return partes().filter(p -> p.concede().usos() != null).flatMap(p -> {
            Usos usos = p.concede().usos();
            int nivel = p.origem().nivel();
            if (p.concede() instanceof Caracteristica c && c.escolha() != null && c.escolha().magia() != null
                    && c.escolha().magia().arcano()) {
                // Regra: cada arcano sai uma vez por descanso longo, e não um no lugar do outro
                return estado.escolhas().getOrDefault(p.chave(), List.of()).stream().map(magia -> {
                    String chave = p.chave() + "/" + magia;
                    return new Contador(chave, c.nome(), 1, Math.min(1, estado.gastos().getOrDefault(chave, 0)), false,
                            DescansoQueDevolve.LONGO, false, false, magia);
                });
            }
            int total = usos.total(nivel, atributos);
            int gastos = total == Usos.SEM_LIMITE ? 0 : Math.min(total, estado.gastos().getOrDefault(p.chave(), 0));
            return Stream.of(new Contador(p.chave(), p.concede().nome(), total, gastos, usos.emPontos(),
                    usos.voltaNo(DescansoQueDevolve.CURTO, nivel) ? DescansoQueDevolve.CURTO : DescansoQueDevolve.LONGO,
                    p.ativavel(), estado.ativas().contains(p.chave()), null));
        }).toList();
    }

    /** Gasta usos (ou pontos). Numa característica que se ativa, também começa. */
    public CaracteristicasDoPersonagem usar(String chave, int quantidade, Atributos atributos) {
        Contador contador = contador(chave, atributos);
        if (contador.ativa()) {
            throw new RegraVioladaException(List.of(contador.nome() + " já está ativa"));
        }
        if (quantidade < 1 || (quantidade > 1 && !contador.emPontos())) {
            throw new RegraVioladaException(List.of("Gaste um uso por vez"));
        }
        if (quantidade > contador.restantes()) {
            throw new RegraVioladaException(List.of(contador.restantes() == 0
                    ? contador.nome() + ": não sobrou nenhum uso. Volta no descanso "
                            + (contador.descanso() == DescansoQueDevolve.CURTO ? "curto ou longo" : "longo")
                    : contador.nome() + ": só restam " + contador.restantes()));
        }
        Set<String> ativas = new HashSet<>(estado.ativas());
        if (contador.ativavel()) {
            ativas.add(chave);
        }
        return comGastos(chave, contador.semLimite() ? 0 : contador.gastos() + quantidade, ativas);
    }

    /** Para corrigir um clique errado. */
    public CaracteristicasDoPersonagem devolver(String chave, int quantidade, Atributos atributos) {
        Contador contador = contador(chave, atributos);
        if (quantidade < 1 || contador.gastos() == 0) {
            throw new RegraVioladaException(List.of(contador.nome() + ": não há nada gasto para devolver"));
        }
        return comGastos(chave, Math.max(0, contador.gastos() - quantidade), estado.ativas());
    }

    public CaracteristicasDoPersonagem encerrar(String chave) {
        Set<String> ativas = new HashSet<>(estado.ativas());
        ativas.remove(chave);
        return com(new Estado(estado.escolhas(), estado.gastos(), ativas));
    }

    /** Ficar inconsciente ou descansar encerra o que estava ativo. */
    public CaracteristicasDoPersonagem encerrarTudo() {
        return comAtivas(Set.of());
    }

    public CaracteristicasDoPersonagem comAtivas(Set<String> ativas) {
        return com(new Estado(estado.escolhas(), estado.gastos(), ativas));
    }

    /** O descanso longo devolve tudo; o curto, só o que volta nele. */
    public CaracteristicasDoPersonagem aposDescanso(DescansoQueDevolve tipo) {
        Map<String, Integer> gastos = new HashMap<>(estado.gastos());
        if (tipo == DescansoQueDevolve.LONGO) {
            gastos.clear();
        } else {
            partes().filter(p -> p.concede().usos() != null && p.concede().usos().voltaNo(tipo, p.origem().nivel()))
                    .forEach(p -> gastos.remove(p.chave()));
        }
        return com(new Estado(estado.escolhas(), gastos, Set.of()));
    }

    /** Sem o que era de uma subclasse que a pessoa trocou. */
    public CaracteristicasDoPersonagem esquecer(String codigoDaOrigem) {
        String comeco = codigoDaOrigem + "/";
        Map<String, List<String>> escolhas = new HashMap<>(estado.escolhas());
        escolhas.keySet().removeIf(k -> k.startsWith(comeco));
        Map<String, Integer> gastos = new HashMap<>(estado.gastos());
        gastos.keySet().removeIf(k -> k.startsWith(comeco));
        Set<String> ativas = new HashSet<>(estado.ativas());
        ativas.removeIf(k -> k.startsWith(comeco));
        return com(new Estado(escolhas, gastos, ativas));
    }

    public Ganha ganha(String chave) {
        return ganhas.stream().filter(g -> g.chave().equals(chave)).findFirst()
                .orElseThrow(() -> new RegraVioladaException(List.of("Você não tem essa característica")));
    }

    private Contador contador(String chave, Atributos atributos) {
        return contadores(atributos).stream().filter(c -> c.chave().equals(chave)).findFirst()
                .orElseThrow(() -> new RegraVioladaException(List.of("Essa característica não tem contador de usos")));
    }

    private CaracteristicasDoPersonagem comGastos(String chave, int novos, Set<String> ativas) {
        Map<String, Integer> gastos = new HashMap<>(estado.gastos());
        if (novos == 0) {
            gastos.remove(chave);
        } else {
            gastos.put(chave, novos);
        }
        return com(new Estado(estado.escolhas(), gastos, ativas));
    }

    public CaracteristicasDoPersonagem com(Estado novo) {
        return new CaracteristicasDoPersonagem(origens, novo, naConta);
    }
}
