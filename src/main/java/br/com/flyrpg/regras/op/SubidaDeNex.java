package br.com.flyrpg.regras.op;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.op.Agente.PoderEscolhido;
import br.com.flyrpg.regras.op.Nex.Ganho;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** O próximo passo de NEX: o que escolher, a conferência e a ficha nova. */
public final class SubidaDeNex {

    /**
     * @param trilha           a trilha, no 10%; ou a de onde vem a Versatilidade, no 50%
     * @param poder            o poder de classe
     * @param poderParanormal  quando o poder é Transcender
     * @param escolhaDoPoder   o elemento ou o ritual, nos poderes que pedem um
     * @param pericias         as que sobem de grau (35% e 70%) ou as duas do Treinamento em Perícia
     * @param periciaNova      a que o Intelecto a mais treina
     * @param rituais          os que aprende agora
     */
    public record Pedido(String trilha, String poder, String poderParanormal, String escolhaDoPoder, Atributo atributo,
                         Set<Pericia> pericias, Pericia periciaNova, List<String> rituais) {

        public Pedido {
            pericias = pericias == null ? Set.of() : Set.copyOf(pericias);
            rituais = rituais == null ? List.of() : List.copyOf(rituais);
        }
    }

    /** O que o próximo passo pede. */
    public record Proximo(int nex, List<Ganho> ganhos, int graus, int rituais, int circuloMaximo, boolean escolheTrilha,
                          boolean podeAumentarAtributo) {
    }

    /**
     * O que dá para escolher no próximo passo.
     *
     * @param poderes        cada poder da classe ou paranormal, com o que falta para poder escolher (vazio: pode)
     * @param periciasQueSobem as que ainda têm grau para subir neste NEX
     * @param circulo        o maior círculo dos rituais que aprende
     */
    public record Opcoes(Map<String, OpcaoDePoder> poderes, List<Pericia> periciasQueSobem, int circulo) {
    }

    /** @param pede o que se escolhe junto; null se nada */
    public record OpcaoDePoder(List<String> falta, Poder.Escolha pede) {
    }

    private SubidaDeNex() {
    }

    /** O atributo que aumenta junto não conta aqui: na hora de subir ele conta. */
    public static Opcoes opcoes(Agente agente, Livro livro) {
        Proximo proximo = proximo(agente);
        int passo = agente.passo() + 1;
        Agente agora = new Agente(agente.conceito(), agente.classe(), passo, agente.atributos(), agente.origem(),
                agente.trilha(), agente.trilhaVersatil(), agente.treinos(), agente.peritas(), agente.poderes(),
                agente.rituais(), agente.itens(), agente.prestigio(), agente.recursos(), agente.condicoes());
        Map<String, OpcaoDePoder> poderes = new LinkedHashMap<>();
        livro.poderes().stream().filter(p -> p.tipo() == Poder.Tipo.PARANORMAL || p.serveParaAClasse(agente.classe()))
                .forEach(p -> poderes.put(p.codigo(), new OpcaoDePoder(agora.temPoder(p.codigo()) && !p.repete()
                        ? List.of("já tem") : Requisito.oQueFalta(p.requisito(), agora, livro), p.pede())));
        List<Pericia> sobem = Arrays.stream(Pericia.values()).filter(p -> {
            Treino atual = agente.treinoEm(p);
            return atual.proximo() != atual && Nex.porcento(passo) >= atual.proximo().nexMinimo();
        }).toList();
        return new Opcoes(poderes, sobem,
                agente.classe() == Classe.OCULTISTA ? proximo.circuloMaximo() : circuloDoPoder(passo));
    }

    public static Proximo proximo(Agente agente) {
        if (agente.passo() >= Nex.ULTIMO_PASSO) {
            throw new RegraVioladaException(List.of("O agente já está no NEX 99%"));
        }
        int passo = agente.passo() + 1;
        List<Ganho> ganhos = Nex.ganhosDo(passo);
        return new Proximo(Nex.porcento(passo), ganhos,
                ganhos.contains(Ganho.GRAU) ? quantosSobem(agente) : 0,
                agente.classe() == Classe.OCULTISTA ? 1 : 0, Nex.circuloMaximo(passo),
                ganhos.contains(Ganho.TRILHA) && agente.trilha() == null, ganhos.contains(Ganho.ATRIBUTO));
    }

    /** Nunca mais do que as perícias que ainda têm para onde subir. */
    private static int quantosSobem(Agente agente) {
        int podem = (int) agente.treinos().values().stream().filter(t -> t != Treino.DESTREINADO && t != Treino.EXPERT).count();
        return Math.min(podem, agente.classe().grausPorAumento(agente.atributos().intelecto()));
    }

    public static Agente subir(Agente antes, Pedido pedido, Livro livro) {
        Proximo proximo = proximo(antes);
        int passo = antes.passo() + 1;
        List<String> erros = new ArrayList<>();
        Map<Pericia, Treino> treinos = new EnumMap<>(Pericia.class);
        treinos.putAll(antes.treinos());
        List<PoderEscolhido> poderes = new ArrayList<>(antes.poderes());
        Atributos atributos = antes.atributos();
        String trilha = antes.trilha();
        String trilhaVersatil = antes.trilhaVersatil();

        if (proximo.podeAumentarAtributo()) {
            if (pedido.atributo() == null) {
                erros.add("Escolha o atributo que aumenta");
            } else if (atributos.de(pedido.atributo()) >= Atributos.MAXIMO) {
                erros.add(pedido.atributo().nome() + " já está em " + Atributos.MAXIMO + ", o máximo");
            } else {
                atributos = atributos.mais(pedido.atributo(), 1);
                if (pedido.atributo() == Atributo.INTELECTO) {
                    treinarNova(pedido.periciaNova(), treinos, erros);
                }
            }
        }
        if (proximo.escolheTrilha()) {
            Trilha escolhida = pedido.trilha() == null ? null : livro.trilha(pedido.trilha()).orElse(null);
            if (escolhida == null) {
                erros.add("Escolha a trilha");
            } else if (escolhida.classe() != antes.classe()) {
                erros.add("A trilha " + escolhida.nome() + " é de outra classe");
            } else {
                trilha = escolhida.codigo();
            }
        }
        if (proximo.ganhos().contains(Ganho.GRAU)) {
            if (pedido.pericias().size() != proximo.graus()) {
                erros.add("Escolha " + proximo.graus() + " perícias para subir de grau");
            }
            for (Pericia p : pedido.pericias()) {
                if (treinos.getOrDefault(p, Treino.DESTREINADO) == Treino.DESTREINADO) {
                    erros.add(p.nome() + " não é treinada");
                } else {
                    subirGrau(p, passo, treinos, erros);
                }
            }
        }

        boolean versatilidade = proximo.ganhos().contains(Ganho.VERSATILIDADE);
        int rituaisAMais = 0;
        if (versatilidade && pedido.poder() == null) {
            Trilha outra = pedido.trilha() == null ? null : livro.trilha(pedido.trilha()).orElse(null);
            if (outra == null) {
                erros.add("Escolha um poder ou o começo de outra trilha");
            } else if (outra.classe() != antes.classe() || outra.codigo().equals(trilha)) {
                erros.add("A Versatilidade pede outra trilha da mesma classe");
            } else {
                trilhaVersatil = outra.codigo();
            }
        } else if (versatilidade || proximo.ganhos().contains(Ganho.PODER)) {
            // Confere os requisitos já com o NEX novo
            Agente agora = new Agente(antes.conceito(), antes.classe(), passo, atributos, antes.origem(), trilha,
                    trilhaVersatil, treinos, antes.peritas(), poderes, antes.rituais(), antes.itens(), antes.prestigio(),
                    antes.recursos(), antes.condicoes());
            rituaisAMais = escolherPoder(agora, pedido, treinos, poderes, erros, livro);
        }

        int circulo = antes.classe() == Classe.OCULTISTA ? proximo.circuloMaximo() : circuloDoPoder(passo);
        erros.addAll(CriacaoDeAgente.errosDosRituais(pedido.rituais(), antes.rituais(), proximo.rituais() + rituaisAMais,
                circulo, livro));
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        List<String> rituais = new ArrayList<>(antes.rituais());
        rituais.addAll(pedido.rituais());
        Agente novo = new Agente(antes.conceito(), antes.classe(), passo, atributos, antes.origem(), trilha, trilhaVersatil,
                treinos, antes.peritas(), poderes, rituais, antes.itens(), antes.prestigio(), antes.recursos(),
                antes.condicoes());
        return novo.comNexLiberado(antes.nexLiberado() - 1).comRecursos(antes.recursos().comNovosMaximos(
                CalculadoraDoAgente.calcular(antes, livro).maximos(), CalculadoraDoAgente.calcular(novo, livro).maximos()));
    }

    /** @return quantos rituais o poder ensina */
    private static int escolherPoder(Agente agente, Pedido pedido, Map<Pericia, Treino> treinos,
                                     List<PoderEscolhido> poderes, List<String> erros, Livro livro) {
        Poder poder = pedido.poder() == null ? null : livro.poder(pedido.poder()).orElse(null);
        if (poder == null) {
            erros.add("Escolha o poder");
            return 0;
        }
        if (!poder.serveParaAClasse(agente.classe())) {
            erros.add(poder.nome() + " não é da sua classe");
        }
        conferir(poder, agente, erros, livro);
        if (poder.codigo().equals(Poder.TRANSCENDER)) {
            Poder paranormal = pedido.poderParanormal() == null ? null : livro.poder(pedido.poderParanormal()).orElse(null);
            if (paranormal == null || paranormal.tipo() != Poder.Tipo.PARANORMAL) {
                erros.add("Escolha o poder paranormal");
                return 0;
            }
            conferir(paranormal, agente, erros, livro);
            conferirEscolha(paranormal, pedido.escolhaDoPoder(), agente, erros);
            poderes.add(new PoderEscolhido(poder.codigo(), agente.passo(), null));
            poderes.add(new PoderEscolhido(paranormal.codigo(), agente.passo(), pedido.escolhaDoPoder()));
            return paranormal.codigo().equals(Poder.APRENDER_RITUAL) ? 1 : 0;
        }
        if (poder.codigo().equals(Poder.TREINAMENTO_EM_PERICIA)) {
            if (pedido.pericias().size() != 2) {
                erros.add("O Treinamento em Perícia pede duas perícias");
            }
            pedido.pericias().forEach(p -> subirGrau(p, agente.passo(), treinos, erros));
        }
        conferirEscolha(poder, pedido.escolhaDoPoder(), agente, erros);
        poderes.add(new PoderEscolhido(poder.codigo(), agente.passo(), pedido.escolhaDoPoder()));
        return 0;
    }

    private static void conferirEscolha(Poder poder, String escolha, Agente agente, List<String> erros) {
        if (poder.pede() == Poder.Escolha.ELEMENTO && Arrays.stream(Elemento.values())
                .noneMatch(e -> e != Elemento.MEDO && e.name().equals(escolha))) {
            erros.add(poder.nome() + " pede um elemento: Conhecimento, Energia, Morte ou Sangue");
        }
        if (poder.pede() == Poder.Escolha.RITUAL && !agente.rituais().contains(escolha)) {
            erros.add(poder.nome() + " pede um ritual que você já conhece");
        }
    }

    private static void conferir(Poder poder, Agente agente, List<String> erros, Livro livro) {
        if (agente.temPoder(poder.codigo()) && !poder.repete()) {
            erros.add("Você já tem " + poder.nome());
        }
        List<String> falta = Requisito.oQueFalta(poder.requisito(), agente, livro);
        if (!falta.isEmpty()) {
            erros.add(poder.nome() + " pede " + String.join(", ", falta));
        }
    }

    /** O maior círculo de quem aprende ritual por um poder paranormal, sem ser ocultista. */
    private static int circuloDoPoder(int passo) {
        int nex = Nex.porcento(passo);
        return nex >= 75 ? 3 : nex >= 45 ? 2 : 1;
    }

    private static void subirGrau(Pericia pericia, int passo, Map<Pericia, Treino> treinos, List<String> erros) {
        Treino atual = treinos.getOrDefault(pericia, Treino.DESTREINADO);
        Treino proximo = atual.proximo();
        if (proximo == atual) {
            erros.add(pericia.nome() + " já está no grau máximo");
        } else if (Nex.porcento(passo) < proximo.nexMinimo()) {
            erros.add(pericia.nome() + " só chega a " + proximo.nome().toLowerCase() + " no NEX " + proximo.nexMinimo() + "%");
        } else {
            treinos.put(pericia, proximo);
        }
    }

    private static void treinarNova(Pericia nova, Map<Pericia, Treino> treinos, List<String> erros) {
        if (nova == null) {
            erros.add("Mais Intelecto treina uma perícia nova: escolha qual");
        } else if (treinos.getOrDefault(nova, Treino.DESTREINADO) != Treino.DESTREINADO) {
            erros.add(nova.nome() + " já é treinada");
        } else {
            treinos.put(nova, Treino.TREINADO);
        }
    }
}
