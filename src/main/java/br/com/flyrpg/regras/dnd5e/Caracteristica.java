package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.Efeito.DescansoQueDevolve;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Algo que a classe ou a subclasse dá em um nível: o texto e o que a ficha faz sozinha com ele.
 *
 * @param nivel     o nível da classe em que chega
 * @param exige     só vale para quem escolheu a opção com este código; null na maioria
 * @param ativavel  gasta um uso para começar, e os efeitos só valem enquanto durar (a Fúria)
 * @param escolha   o que o jogador escolhe nela, ou null
 */
public record Caracteristica(String codigo, String nome, int nivel, String descricao, String exige,
                             List<Faixa> efeitos, Traje condicao, Usos usos, boolean ativavel, DanoExtra danoExtra,
                             Map<Integer, List<String>> magias, List<String> aVontade, Escolha escolha)
        implements Concede {

    public static final int MAXIMO_DE_LETRAS = 10_000;
    private static final int MAXIMO_DE_USOS = 100;
    private static final int MAXIMO_DE_OPCOES = 60;

    public Caracteristica {
        descricao = descricao == null ? "" : descricao.strip();
        efeitos = lista(efeitos);
        magias = porNivel(magias);
        aVontade = lista(aVontade);
    }

    /** Os efeitos que valem a partir de um nível. Só a última faixa alcançada conta. */
    public record Faixa(int nivel, List<Efeito> efeitos) {

        public Faixa {
            efeitos = lista(efeitos);
        }
    }

    /** Como o personagem precisa estar vestido para o efeito valer. */
    public enum Traje {
        /** Nem armadura nem escudo. */
        SEM_ARMADURA,
        SEM_ARMADURA_PESADA,
        COM_ARMADURA;

        boolean vale(Armadura armadura, boolean escudo) {
            return switch (this) {
                case SEM_ARMADURA -> armadura == null && !escudo;
                case SEM_ARMADURA_PESADA -> armadura == null || armadura.tipo() != TipoDeArmadura.PESADA;
                case COM_ARMADURA -> armadura != null;
            };
        }
    }

    /**
     * Quantas vezes dá para usar: a faixa do nível, mais o atributo, mais tantos por nível (os pontos de ki).
     *
     * @param base       soma ao modificador do atributo (Sentido Divino: 1 + CAR)
     * @param faixas     nível → usos; {@link #SEM_LIMITE} quando deixa de ter limite
     * @param curtoDesde o nível em que passa a voltar também no descanso curto, ou null
     */
    public record Usos(int base, Map<Integer, Integer> faixas, Atributo atributo, int vezesONivel,
                       DescansoQueDevolve descanso, Integer curtoDesde) {

        public static final int SEM_LIMITE = -1;

        public Usos {
            faixas = porNivel(faixas);
        }

        /** O total neste nível da classe; {@link #SEM_LIMITE} se não tem limite. */
        int total(int nivel, Atributos atributos) {
            int daFaixa = naFaixa(faixas, nivel).orElse(0);
            if (daFaixa == SEM_LIMITE) {
                return SEM_LIMITE;
            }
            int total = base + daFaixa + vezesONivel * nivel;
            if (atributo == null) {
                return total;
            }
            // Regra: "igual ao modificador, no mínimo uma vez"; o Sentido Divino já soma 1 e não tem mínimo
            return Math.max(base == 0 ? 1 : 0, total + atributos.modificador(atributo));
        }

        /** Os pontos (ki, feitiçaria, cura pelas mãos) se gastam vários de uma vez. */
        boolean emPontos() {
            return vezesONivel > 0;
        }

        boolean voltaNo(DescansoQueDevolve tipo, int nivel) {
            return tipo == DescansoQueDevolve.LONGO || descanso == DescansoQueDevolve.CURTO
                    || (curtoDesde != null && nivel >= curtoDesde);
        }

        List<String> erros() {
            List<String> erros = new ArrayList<>();
            if (descanso == null) {
                erros.add("Diga em qual descanso os usos voltam");
            }
            if (faixas.values().stream().anyMatch(q -> q != SEM_LIMITE && (q < 1 || q > MAXIMO_DE_USOS))
                    || base < 0 || base > MAXIMO_DE_USOS || vezesONivel < 0 || vezesONivel > 10
                    || (base == 0 && faixas.isEmpty() && atributo == null && vezesONivel == 0)) {
                erros.add("Os usos vão de 1 a " + MAXIMO_DE_USOS);
            }
            return erros;
        }
    }

    /**
     * Dados a mais no dano do ataque.
     *
     * @param tipo   null quando é o mesmo da arma
     * @param dados  nível → "3d6"
     * @param sempre entra em todo ataque que serve; senão, a pessoa marca quando vale
     */
    public record DanoExtra(QuandoDoExtra quando, TipoDeDano tipo, Map<Integer, String> dados, boolean sempre) {

        public DanoExtra {
            dados = porNivel(dados);
        }

        List<String> erros() {
            if (quando == null) {
                return List.of("Diga em quais ataques o dano extra vale");
            }
            try {
                dados.values().forEach(Dano::conferir);
            } catch (IllegalArgumentException e) {
                return List.of(e.getMessage());
            }
            return dados.isEmpty() ? List.of("Diga os dados do dano extra") : List.of();
        }
    }

    public enum QuandoDoExtra {
        /** Qualquer ataque com arma. */
        ARMA,
        CORPO_A_CORPO,
        /** Com arma de acuidade ou à distância (Ataque Furtivo). */
        FURTIVO
    }

    /** @param quantas nível → quantas dá para ter escolhidas nesse nível */
    public record Escolha(TipoDeEscolha tipo, Map<Integer, Integer> quantas, List<Opcao> opcoes, FiltroDeMagia magia) {

        public Escolha {
            quantas = porNivel(quantas);
            opcoes = lista(opcoes);
        }

        public int quantasNo(int nivel) {
            return naFaixa(quantas, nivel).orElse(0);
        }

        public Optional<Opcao> opcao(String codigo) {
            return opcoes.stream().filter(o -> o.codigo().equals(codigo)).findFirst();
        }
    }

    public enum TipoDeEscolha {
        OPCAO,
        /** Ganha proficiência em uma perícia. */
        PERICIA,
        /** Dobra a proficiência em uma perícia que já tem. */
        ESPECIALIZACAO,
        MAGIA
    }

    /**
     * De onde vêm as magias da escolha.
     *
     * @param contaNoLimite ocupa o lugar de uma das magias conhecidas (Segredos Mágicos)
     * @param arcano        uma de cada círculo, do 6º em diante, conjurada sem espaço gastando um uso
     */
    public record FiltroDeMagia(boolean qualquerClasse, boolean soTruques, boolean contaNoLimite, boolean arcano) {
    }

    /** Uma das opções de uma escolha: um estilo de luta, uma invocação... */
    public record Opcao(String codigo, String nome, String descricao, int nivelMinimo, String exige,
                        List<Faixa> efeitos, Traje condicao, Usos usos, DanoExtra danoExtra,
                        Map<Integer, List<String>> magias, List<String> aVontade) implements Concede {

        public Opcao {
            descricao = descricao == null ? "" : descricao.strip();
            efeitos = lista(efeitos);
            magias = porNivel(magias);
            aVontade = lista(aVontade);
        }
    }

    /** Desde o 1º nível, sem classe: a de um talento, de uma raça ou de um antecedente. Vazio se não faz nem diz nada. */
    static Optional<Caracteristica> solta(String codigo, String nome, String descricao, List<Efeito> efeitos, Usos usos,
                                          boolean ativavel) {
        if (descricao.isEmpty() && efeitos.isEmpty() && usos == null) {
            return Optional.empty();
        }
        return Optional.of(new Caracteristica(codigo, nome, 1, descricao, null,
                efeitos.isEmpty() ? List.of() : List.of(new Faixa(1, efeitos)), null, usos, ativavel, null, Map.of(),
                List.of(), null));
    }

    static List<String> errosDaSolta(String descricao, Usos usos, boolean ativavel) {
        List<String> erros = new ArrayList<>();
        if (descricao.length() > MAXIMO_DE_LETRAS) {
            erros.add("A descrição pode ter até 10 mil letras");
        }
        if (usos != null) {
            erros.addAll(usos.erros());
        }
        if (ativavel && usos == null) {
            erros.add("Para começar e encerrar, precisa de usos");
        }
        return erros;
    }

    /** O que está errado, em português; vazio se está certo. */
    public List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (nome == null || nome.isBlank() || nome.length() > 80) {
            erros.add("Dê um nome de até 80 letras a cada característica");
        }
        String titulo = nome == null || nome.isBlank() ? "Característica" : nome;
        if (nivel < 1 || nivel > Experiencia.NIVEL_MAXIMO) {
            erros.add(titulo + ": o nível vai de 1 a " + Experiencia.NIVEL_MAXIMO);
        }
        if (escolha != null && (escolha.tipo() == null || escolha.opcoes().size() > MAXIMO_DE_OPCOES
                || escolha.opcoes().stream().anyMatch(o -> o.codigo() == null || o.nome() == null))) {
            erros.add(titulo + ": as opções da escolha estão incompletas");
        }
        errosDe(this).forEach(e -> erros.add(titulo + ": " + e));
        if (escolha != null) {
            escolha.opcoes().forEach(o -> errosDe(o).forEach(e -> erros.add(o.nome() + ": " + e)));
        }
        return erros;
    }

    private static List<String> errosDe(Concede algo) {
        List<String> erros = new ArrayList<>();
        if (algo.descricao().length() > MAXIMO_DE_LETRAS) {
            erros.add("a descrição pode ter até 10 mil letras");
        }
        for (Faixa faixa : algo.efeitos()) {
            if (faixa.efeitos().size() > Efeito.MAXIMO_POR_CONTEUDO) {
                erros.add("no máximo " + Efeito.MAXIMO_POR_CONTEUDO + " efeitos");
            }
            faixa.efeitos().forEach(e -> erros.addAll(e.erros()));
        }
        if (algo.usos() != null) {
            erros.addAll(algo.usos().erros());
        }
        if (algo.danoExtra() != null) {
            erros.addAll(algo.danoExtra().erros());
        }
        return erros;
    }

    /** O valor da maior faixa que o nível já alcançou. */
    static <T> Optional<T> naFaixa(Map<Integer, T> faixas, int nivel) {
        return faixas.entrySet().stream().filter(f -> f.getKey() <= nivel).max(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue);
    }

    private static <T> List<T> lista(List<T> itens) {
        return itens == null ? List.of() : itens.stream().filter(Objects::nonNull).toList();
    }

    private static <T> Map<Integer, T> porNivel(Map<Integer, T> faixas) {
        Map<Integer, T> copia = new TreeMap<>();
        if (faixas != null) {
            faixas.forEach((nivel, valor) -> {
                if (valor != null) {
                    copia.put(nivel, valor);
                }
            });
        }
        return Collections.unmodifiableMap(copia);
    }
}
