package br.com.flyrpg.regras.op;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.op.Agente.ItemNaMochila;
import br.com.flyrpg.regras.op.Agente.PoderEscolhido;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Confere uma ficha que veio de um arquivo: ninguém garante que ela passou pela criação. O que não faz sentido é recusado;
 * o que o livro não conhece sai, com um aviso.
 */
public final class ConferenciaDoAgente {

    private static final int LISTA_NO_MAXIMO = 200;
    private static final int TEXTO_NO_MAXIMO = 200;

    public record Conferido(Agente agente, List<String> avisos) {
    }

    private ConferenciaDoAgente() {
    }

    public static Conferido conferir(Agente veio, Livro livro) {
        List<String> erros = new ArrayList<>();
        if (veio.classe() == null) {
            erros.add("O arquivo não diz a classe");
        }
        if (veio.passo() < 1 || veio.passo() > Nex.ULTIMO_PASSO) {
            erros.add("O NEX vai do passo 1 ao " + Nex.ULTIMO_PASSO);
        }
        if (veio.atributos() == null) {
            erros.add("O arquivo não traz os atributos");
        } else {
            for (Atributo a : Atributo.values()) {
                if (veio.atributos().de(a) < 0 || veio.atributos().de(a) > Atributos.MAXIMO) {
                    erros.add(a.nome() + " vai de 0 a " + Atributos.MAXIMO);
                }
            }
        }
        if (veio.origem() == null || livro.origem(veio.origem()).isEmpty()) {
            erros.add("A origem \"" + veio.origem() + "\" não existe e não veio no arquivo");
        }
        if (veio.prestigio() < 0 || veio.prestigio() > 9999) {
            erros.add("O prestígio vai de 0 a 9999");
        }
        if (veio.itens().size() > LISTA_NO_MAXIMO || veio.poderes().size() > LISTA_NO_MAXIMO || veio.rituais().size() > LISTA_NO_MAXIMO) {
            erros.add("São itens, poderes ou rituais demais");
        }
        if (grande(veio.conceito())) {
            erros.add("O conceito pode ter até " + TEXTO_NO_MAXIMO + " letras");
        }
        for (ItemNaMochila i : veio.itens()) {
            if (i.nome() == null || i.nome().isBlank() || i.nome().length() > 60 || grande(i.nota()) || i.quantidade() < 1
                    || i.quantidade() > 99 || i.espacos() < 0 || i.espacos() > 99 || i.categoria() < 0 || i.categoria() > 4) {
                erros.add("Um dos itens tem um valor que não existe");
                break;
            }
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        List<String> avisos = new ArrayList<>();
        List<PoderEscolhido> poderes = veio.poderes().stream().filter(p -> fica(p.codigo() != null
                && livro.poder(p.codigo()).isPresent(), "O poder", p.codigo(), avisos)).toList();
        List<String> rituais = veio.rituais().stream().distinct()
                .filter(r -> fica(livro.ritual(r).isPresent(), "O ritual", r, avisos)).toList();
        String trilha = trilha(veio.trilha(), veio.classe(), livro, avisos);
        String versatil = trilha(veio.trilhaVersatil(), veio.classe(), livro, avisos);

        // Cada item ganha um código novo: com dois iguais, um clique mudaria os dois
        List<ItemNaMochila> itens = new ArrayList<>();
        for (ItemNaMochila i : veio.itens()) {
            boolean conhecido = i.codigo() == null || livro.item(i.codigo()).isPresent() || livro.arma(i.codigo()).isPresent();
            if (!conhecido) {
                avisos.add(i.nome() + " veio só com o nome e os espaços");
            }
            String id = "i" + (itens.size() + 1);
            itens.add(new ItemNaMochila(id, conhecido ? i.codigo() : null, i.nome().strip(), i.quantidade(), i.espacos(),
                    i.categoria(), conhecido && i.emUso(), i.pericia(), i.nota()));
        }
        Agente limpo = new Agente(veio.conceito(), veio.classe(), veio.passo(), veio.atributos(), veio.origem(), trilha,
                versatil, veio.treinos(), veio.classe() == Classe.ESPECIALISTA ? veio.peritas() : Set.of(), poderes, rituais,
                itens, veio.prestigio(), null, veio.condicoes());
        return new Conferido(limpo.comRecursos(recursos(veio.recursos(), CalculadoraDoAgente.calcular(limpo, livro).maximos())),
                avisos);
    }

    private static Recursos recursos(Recursos veio, Recursos.Maximos max) {
        if (veio == null) {
            return Recursos.cheios(max);
        }
        return new Recursos(Math.clamp(veio.pv(), 0, max.pv()), Math.clamp(veio.pvTemporarios(), 0, 999),
                Math.clamp(veio.pe(), 0, max.pe()), Math.clamp(veio.sanidade(), 0, max.sanidade()),
                veio.morte(), veio.loucura());
    }

    private static String trilha(String codigo, Classe classe, Livro livro, List<String> avisos) {
        boolean serve = codigo != null && livro.trilha(codigo).filter(t -> t.classe() == classe).isPresent();
        return codigo == null || fica(serve, "A trilha", codigo, avisos) ? codigo : null;
    }

    private static boolean fica(boolean serve, String oQue, String codigo, List<String> avisos) {
        if (!serve) {
            avisos.add(oQue + " \"" + codigo + "\" não existe aqui e ficou de fora");
        }
        return serve;
    }

    private static boolean grande(String texto) {
        return texto != null && texto.length() > TEXTO_NO_MAXIMO;
    }
}
