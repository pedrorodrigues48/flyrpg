package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * As regras de escolher e conjurar magias.
 * Recebe o catálogo como função (código → magia) pra não depender de onde as magias estão guardadas.
 */
public final class Conjurador {

    private final Function<String, Optional<Magia>> catalogo;

    public Conjurador(Function<String, Optional<Magia>> catalogo) {
        this.catalogo = catalogo;
    }

    /**
     * Confere a escolha de truques e magias e devolve tudo pronto, com os espaços cheios.
     * Pode escolher menos que o limite; nunca mais.
     */
    public MagiasDoPersonagem escolher(Conjuracao conjuracao, int nivel, Atributos atributos,
                                       Set<String> truques, Set<String> magias) {
        return escolher(conjuracao, nivel, atributos, truques, magias, MagiasConcedidas.NENHUMA);
    }

    public MagiasDoPersonagem escolher(Conjuracao conjuracao, int nivel, Atributos atributos,
                                       Set<String> truques, Set<String> magias, MagiasConcedidas concedidas) {
        List<String> erros = new ArrayList<>();
        Espacos espacos = conjuracao.espacosNo(nivel);
        String classe = conjuracao.codigoDaClasse();

        for (String codigo : truques) {
            buscar(codigo, erros).ifPresent(magia -> {
                if (!magia.truque()) {
                    erros.add(magia.nome() + " não é truque");
                } else if (!magia.daClasse(classe)) {
                    erros.add(magia.nome() + " não está na lista de magias da classe");
                }
            });
        }
        for (String codigo : magias) {
            buscar(codigo, erros).ifPresent(magia -> {
                if (magia.truque()) {
                    erros.add(magia.nome() + " é truque: vai na lista de truques");
                } else if (!magia.daClasse(classe) && !concedidas.naLista().contains(codigo)) {
                    erros.add(magia.nome() + " não está na lista de magias da classe");
                } else if (magia.circulo() > espacos.circuloMaisAlto()) {
                    erros.add(magia.nome() + " é de " + magia.circulo() + "º círculo; no nível " + nivel
                            + " o máximo é " + espacos.circuloMaisAlto() + "º");
                }
            });
        }
        int limiteDeTruques = conjuracao.truquesNo(nivel);
        if (truques.size() > limiteDeTruques) {
            erros.add("Escolheu " + truques.size() + " truques; no nível " + nivel + " são no máximo " + limiteDeTruques);
        }
        int limiteDeMagias = Math.max(0, conjuracao.limiteDeMagias(nivel, atributos) - concedidas.ocupadas());
        if (magias.size() > limiteDeMagias) {
            String verbo = conjuracao.prepara() ? "preparar" : "conhecer";
            erros.add("Escolheu " + magias.size() + " magias; dá pra " + verbo + " no máximo " + limiteDeMagias);
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return new MagiasDoPersonagem(truques, magias, espacos, null);
    }

    /**
     * Conjura uma magia.
     *
     * @param circuloDoEspaco o círculo do espaço a gastar: igual ou maior que o da magia (maior = conjurar num círculo acima).
     *                        Ignorado pra truque e ritual.
     * @param comoRitual      conjura como ritual, sem gastar espaço (só magias de ritual, nas classes que podem)
     */
    public ResultadoDaConjuracao conjurar(Conjuracao conjuracao, MagiasDoPersonagem atual,
                                          String codigoDaMagia, int circuloDoEspaco, boolean comoRitual) {
        return conjurar(conjuracao, atual, codigoDaMagia, circuloDoEspaco, false, comoRitual, MagiasConcedidas.NENHUMA);
    }

    /** @param dePacto gasta um espaço de pacto, de quem também tem os comuns. Com círculo 0, a magia que uma característica deixa conjurar à vontade sai sem gastar espaço. */
    public ResultadoDaConjuracao conjurar(Conjuracao conjuracao, MagiasDoPersonagem atual, String codigoDaMagia,
                                          int circuloDoEspaco, boolean dePacto, boolean comoRitual,
                                          MagiasConcedidas concedidas) {
        List<String> erros = new ArrayList<>();
        Magia magia = buscar(codigoDaMagia, erros).orElseThrow(() -> new RegraVioladaException(erros));

        boolean semEspaco = circuloDoEspaco == 0 && concedidas.semEspaco().contains(magia.codigo());
        boolean sabe = semEspaco || concedidas.sempre().contains(magia.codigo()) || (magia.truque() ? atual.truques().contains(magia.codigo()) : atual.magias().contains(magia.codigo()));
        if (!sabe) {
            String lista = conjuracao.prepara() && !magia.truque() ? "preparada" : "conhecida";
            throw new RegraVioladaException(List.of(magia.nome() + " não está entre as magias " + lista + "s"));
        }

        Espacos espacos = dePacto ? atual.pacto() : atual.espacos();
        int circuloGasto = 0;
        if (comoRitual) {
            if (!magia.ritual()) {
                erros.add(magia.nome() + " não é ritual");
            } else if (!conjuracao.conjuraRituais()) {
                erros.add("Essa classe não conjura rituais");
            }
        } else if (!magia.truque() && !semEspaco) {
            if (circuloDoEspaco < magia.circulo()) {
                erros.add(magia.nome() + " é de " + magia.circulo() + "º círculo: precisa de espaço de "
                        + magia.circulo() + "º ou maior");
            } else {
                espacos = espacos.gastar(circuloDoEspaco);
                circuloGasto = circuloDoEspaco;
            }
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        MagiasDoPersonagem depois = dePacto ? atual.comPacto(espacos) : atual.comEspacos(espacos);
        String encerrada = null;
        if (magia.concentracao()) {
            // Só dá pra manter uma concentração: a nova derruba a antiga
            encerrada = atual.concentrandoEm();
            depois = depois.comConcentracaoEm(magia.codigo());
        }
        return new ResultadoDaConjuracao(depois, circuloGasto, encerrada);
    }

    private Optional<Magia> buscar(String codigo, List<String> erros) {
        Optional<Magia> magia = catalogo.apply(codigo);
        if (magia.isEmpty()) {
            erros.add("Magia não existe: " + codigo);
        }
        return magia;
    }
}
