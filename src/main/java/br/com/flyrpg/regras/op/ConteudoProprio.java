package br.com.flyrpg.regras.op;

import br.com.flyrpg.dados.ExpressaoDeDados;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Confere o que alguém cria para o OP. Cada método devolve tudo o que está errado; vazio se está certo. */
public final class ConteudoProprio {

    private static final int TEXTO = 10_000;
    private static final int LINHA = 200;
    private static final int EFEITOS = 20;
    private static final int VALOR_DO_EFEITO = 50;
    private static final int DADOS_DA_ARMA = 12;
    private static final int ACOES = 40;
    /** Em que NEX uma trilha dá habilidade. */
    private static final Set<Integer> NEX_DA_TRILHA = Set.of(10, 40, 65, 99);

    private final List<String> erros = new ArrayList<>();

    private ConteudoProprio() {
    }

    public static List<String> erros(OrigemDoAgente o) {
        ConteudoProprio c = new ConteudoProprio();
        c.texto(o.descricao());
        c.se(o.pericias().size() > OrigemDoAgente.PERICIAS, "A origem treina até " + OrigemDoAgente.PERICIAS + " perícias");
        c.se(o.pericias().stream().distinct().count() < o.pericias().size(), "A mesma perícia aparece duas vezes");
        if (o.poder() != null) {
            c.linha(o.poder().nome(), "o nome do poder da origem");
            c.texto(o.poder().descricao());
        }
        c.efeitos(o.efeitos());
        return c.erros;
    }

    public static List<String> erros(Poder p) {
        ConteudoProprio c = new ConteudoProprio();
        c.se(p.tipo() == null, "Diga se o poder é de classe ou paranormal");
        c.texto(p.descricao());
        c.curta(p.requisito());
        c.curta(p.custo());
        c.efeitos(p.efeitos());
        return c.erros;
    }

    /** Só ficam em "de" as classes, num poder de classe, ou o elemento, num paranormal. */
    public static Poder arrumar(Poder p) {
        if (p.tipo() == null) {
            return p;
        }
        Set<String> servem = Arrays.stream(p.tipo() == Poder.Tipo.CLASSE ? Classe.values() : Elemento.values())
                .map(Enum::name).collect(Collectors.toSet());
        return new Poder(p.codigo(), p.nome(), p.tipo(), p.de().stream().filter(servem::contains).distinct().toList(),
                p.requisito(), p.custo(), p.descricao(), p.efeitos());
    }

    public static List<String> erros(Trilha t) {
        ConteudoProprio c = new ConteudoProprio();
        c.se(t.classe() == null, "Escolha a classe da trilha");
        c.texto(t.descricao());
        c.se(t.habilidades().isEmpty(), "A trilha precisa de pelo menos uma habilidade");
        c.se(t.habilidades().stream().map(Trilha.HabilidadeDeTrilha::nex).distinct().count() < t.habilidades().size(),
                "Só cabe uma habilidade em cada NEX");
        for (Trilha.HabilidadeDeTrilha h : t.habilidades()) {
            c.se(!NEX_DA_TRILHA.contains(h.nex()), "A trilha dá habilidade nos NEX 10%, 40%, 65% e 99%");
            c.linha(h.nome(), "o nome de cada habilidade");
            c.curta(h.custo());
            c.texto(h.descricao());
            c.efeitos(h.efeitos());
        }
        return c.erros;
    }

    public static List<String> erros(Ritual r) {
        ConteudoProprio c = new ConteudoProprio();
        c.se(r.elemento() == null, "Escolha o elemento do ritual");
        c.entre(r.circulo(), 1, Ritual.ULTIMO_CIRCULO, "O círculo");
        c.linha(r.execucao(), "a execução");
        c.linha(r.alcance(), "o alcance");
        c.linha(r.duracao(), "a duração");
        c.curta(r.alvo());
        c.curta(r.resistencia());
        if (r.dano() != null) {
            c.dados(r.dano().dados(), "O dano do ritual");
            c.linha(r.dano().tipo(), "o tipo de dano");
        }
        for (Integer aMais : Arrays.asList(r.discente(), r.verdadeiro())) {
            c.entre(aMais == null ? 0 : aMais, 0, 50, "O PE a mais de cada forma");
        }
        c.texto(r.descricao());
        return c.erros;
    }

    public static List<String> erros(ArmaDoAgente a) {
        ConteudoProprio c = new ConteudoProprio();
        c.categoriaEEspacos(a.categoria(), a.espacos());
        c.soDados(a.dano());
        if (a.danoComDuasMaos() != null) {
            c.soDados(a.danoComDuasMaos());
        }
        c.entre(a.margem(), 2, 20, "A margem de ameaça");
        c.entre(a.multiplicador(), 2, 10, "O multiplicador do crítico");
        c.linha(a.tipoDeDano(), "o tipo de dano");
        c.curta(a.alcance());
        c.curta(a.municao());
        c.se(a.empunhadura() == null, "Diga com quantas mãos a arma é usada");
        c.se(a.proficiencia() == null, "Diga quem sabe usar a arma");
        c.se(a.uso() == null, "Diga se a arma é corpo a corpo, de disparo ou de fogo");
        return c.erros;
    }

    public static List<String> erros(ItemDoAgente i) {
        ConteudoProprio c = new ConteudoProprio();
        c.se(i.tipo() == null, "Escolha o que o item é");
        c.categoriaEEspacos(i.categoria(), i.espacos());
        c.texto(i.descricao());
        c.efeitos(i.efeitos());
        return c.erros;
    }

    public static List<String> erros(Ameaca a) {
        ConteudoProprio c = new ConteudoProprio();
        c.entre(a.vd(), 0, 999, "O VD");
        c.se(a.tamanho() == null, "Escolha o tamanho");
        c.se(a.tipo() == null, "Escolha o que a ameaça é");
        c.entre(a.defesa(), 0, 99, "A Defesa");
        c.entre(a.pv(), 1, 9999, "Os PV");
        c.se(a.deslocamento() < 0 || a.deslocamento() > 200, "O deslocamento vai de 0 a 200 m");
        if (a.atributos() == null) {
            c.erros.add("Faltam os atributos");
        } else {
            for (Atributo atributo : Atributo.values()) {
                c.entre(a.atributos().de(atributo), 0, 20, "Cada atributo");
            }
        }
        a.pericias().values().forEach(bonus -> c.entre(bonus, -50, 99, "O bônus de cada perícia"));
        for (Ameaca.DefesaDaAmeaca d : a.defesas()) {
            c.se(d.classe() == null || d.danos().isEmpty(), "Cada resistência precisa dizer contra que dano");
            c.entre(d.valor(), d.classe() == Ameaca.DefesaDaAmeaca.Classe.RESISTENTE ? 1 : 0, 999, "O valor da resistência");
        }
        if (a.presenca() != null) {
            c.entre(a.presenca().dt(), 1, 99, "A DT da presença");
            c.dados(a.presenca().dano(), "O dano da presença");
            c.entre(a.presenca().nexImune() == null ? 5 : a.presenca().nexImune(), 5, 99, "O NEX que não se abala");
        }
        c.se(a.acoes().size() > ACOES, "São ações demais: até " + ACOES);
        for (Ameaca.AcaoDaAmeaca acao : a.acoes()) {
            c.linha(acao.nome(), "o nome de cada ação");
            c.curta(acao.execucao());
            c.texto(acao.descricao());
            if (acao.dano() != null) {
                c.dados(acao.dano(), "O dano de " + acao.nome());
            }
            if (acao.ataque() != null) {
                c.entre(acao.ataque().dados(), 1, 20, "Os dados do ataque");
                c.entre(acao.ataque().bonus(), -50, 99, "O bônus do ataque");
                c.entre(acao.ataque().margem(), 2, 20, "A margem de ameaça");
                c.entre(acao.ataque().multiplicador(), 2, 10, "O multiplicador do crítico");
                c.curta(acao.ataque().alcance());
            }
        }
        c.texto(a.descricao());
        return c.erros;
    }

    // ---------- Por dentro ----------

    private void se(boolean errado, String motivo) {
        if (errado && !erros.contains(motivo)) {
            erros.add(motivo);
        }
    }

    private void entre(int valor, int minimo, int maximo, String oQue) {
        se(valor < minimo || valor > maximo, oQue + " vai de " + minimo + " a " + maximo);
    }

    private void categoriaEEspacos(int categoria, int espacos) {
        entre(categoria, 0, 4, "A categoria");
        entre(espacos, 0, 20, "Os espaços");
    }

    private void linha(String texto, String oQue) {
        se(texto == null || texto.isBlank(), "Falta " + oQue);
        curta(texto);
    }

    private void curta(String texto) {
        se(texto != null && texto.length() > LINHA, "Um dos textos curtos passou de " + LINHA + " letras");
    }

    private void texto(String texto) {
        se(texto != null && texto.length() > TEXTO, "A descrição pode ter até " + TEXTO + " letras");
    }

    private void dados(String dados, String oQue) {
        try {
            ExpressaoDeDados.ler(dados);
        } catch (IllegalArgumentException e) {
            erros.add(oQue + " precisa ser de dados, como 2d6+3");
        }
    }

    /** No crítico os dados da arma se multiplicam: um bônus ali se multiplicaria junto. */
    private void soDados(String dano) {
        se(dano == null || !dano.matches("[1-9]\\d?d(4|6|8|10|12|20|100)")
                || Integer.parseInt(dano.substring(0, dano.indexOf('d'))) > DADOS_DA_ARMA,
                "O dano da arma é só de dados, como 1d8 ou 2d6");
    }

    private void efeitos(List<Efeito> efeitos) {
        se(efeitos.size() > EFEITOS, "São efeitos demais: até " + EFEITOS);
        for (Efeito e : efeitos) {
            if (e.tipo() == null || e.tipo().nome() == null) {
                se(true, "Um dos efeitos não existe para conteúdo próprio");
                continue;
            }
            entre(e.valor(), -VALOR_DO_EFEITO, VALOR_DO_EFEITO, "O valor de cada efeito");
            se(e.tipo() == Efeito.Tipo.PERICIA && Arrays.stream(Pericia.values()).noneMatch(p -> p.name().equals(e.alvo())),
                    "Escolha a perícia do efeito");
            se(e.tipo() == Efeito.Tipo.PROFICIENCIA && Arrays.stream(Proficiencia.values()).noneMatch(p -> p.name().equals(e.alvo())),
                    "Escolha o que o efeito ensina a usar");
        }
    }
}
