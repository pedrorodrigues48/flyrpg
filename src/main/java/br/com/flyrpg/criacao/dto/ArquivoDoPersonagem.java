package br.com.flyrpg.criacao.dto;

import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.personagem.Avanco;
import br.com.flyrpg.personagem.dto.AtributosDto;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * O personagem inteiro em um arquivo. A campanha, as rolagens e a chave da conta não vão junto.
 *
 * @param conteudos o que ele usa e não é do SRD: sem isso, o arquivo não abriria em outra conta
 */
public record ArquivoDoPersonagem(String formato, int versao, Dados personagem, List<Peca> conteudos) {

    public static final String FORMATO = "flyrpg-personagem";
    public static final int VERSAO = 1;

    public ArquivoDoPersonagem(Dados personagem, List<Peca> conteudos) {
        this(FORMATO, VERSAO, personagem, conteudos);
    }

    /** Um conteúdo próprio, com o código por onde o personagem o cita. */
    public record Peca(TipoDeConteudo tipo, String codigo, String nome, String fonte, Map<String, Object> dados,
                       List<Efeito> efeitos) {
    }

    /**
     * @param classes  a primeira é a de quando foi criado
     * @param pvBase   os dados de vida somados, sem a Constituição
     * @param escolhas chave da característica → as opções escolhidas, em ordem
     * @param retrato  a imagem, em base64; null se não tem
     */
    public record Dados(String nome, String raca, String antecedente, List<ClasseDoArquivo> classes, AtributosDto atributos,
                        int pvBase, Vida vida, Bolsa moedas, Avanco avanco, int xp, boolean inspiracao,
                        Boolean caracteristicasNaConta, Set<Pericia> pericias, Set<String> talentos, Set<String> idiomas,
                        Set<String> ferramentas, Map<String, List<String>> escolhas, List<Uso> usos,
                        List<MagiaDoArquivo> magias, List<EspacoGasto> espacosGastos, String concentrandoEm,
                        List<ItemDoArquivo> itens, List<Pagina> diario, byte[] retrato) {

        public Dados {
            classes = lista(classes);
            pericias = pericias == null ? Set.of() : pericias;
            talentos = talentos == null ? Set.of() : talentos;
            idiomas = idiomas == null ? Set.of() : idiomas;
            ferramentas = ferramentas == null ? Set.of() : ferramentas;
            escolhas = escolhas == null ? Map.of() : escolhas;
            usos = lista(usos);
            magias = lista(magias);
            espacosGastos = lista(espacosGastos);
            itens = lista(itens);
            diario = lista(diario);
            moedas = moedas == null ? Bolsa.VAZIA : moedas;
            avanco = avanco == null ? Avanco.MARCOS : avanco;
            caracteristicasNaConta = caracteristicasNaConta == null || caracteristicasNaConta;
        }

        private static <T> List<T> lista(List<T> veio) {
            return veio == null ? List.of() : veio;
        }

        /** Só o que não passa por regra de escolha: o resto entra depois, uma coisa de cada vez. */
        public Dados semEscolhas() {
            List<ItemDoArquivo> guardados = itens.stream().map(i -> new ItemDoArquivo(i.codigo(), i.nome(), i.categoria(),
                    i.pesoEmLibras(), i.quantidade(), false, false, i.cargasGastas())).toList();
            return new Dados(nome, raca, antecedente, classes, atributos, pvBase, vida, moedas, avanco, xp, inspiracao,
                    caracteristicasNaConta, pericias, talentos, Set.of(), Set.of(), Map.of(), List.of(), List.of(),
                    espacosGastos, concentrandoEm, guardados, diario, retrato);
        }

        public Dados comNome(String novo) {
            return new Dados(novo, raca, antecedente, classes, atributos, pvBase, vida, moedas, avanco, xp, inspiracao,
                    caracteristicasNaConta, pericias, talentos, idiomas, ferramentas, escolhas, usos, magias,
                    espacosGastos, concentrandoEm, itens, diario, retrato);
        }
    }

    public record ClasseDoArquivo(String classe, int nivel, String subclasse, int dadosDeVidaGastos) {
    }

    /** O PV e as condições do momento em que foi exportado. */
    public record Vida(int pv, int temporarios, int sucessos, int falhas, boolean morto, int exaustao,
                       Set<Condicao> condicoes) {

        public Vida {
            condicoes = condicoes == null ? Set.of() : condicoes;
        }
    }

    public record Uso(String caracteristica, int gastos, boolean ativa) {
    }

    public record MagiaDoArquivo(String classe, String magia, boolean truque) {
    }

    public record EspacoGasto(int circulo, int usados, boolean dePacto) {
    }

    public record ItemDoArquivo(String codigo, String nome, CategoriaDeItem categoria, double pesoEmLibras, int quantidade,
                                boolean emUso, boolean sintonizado, int cargasGastas) {
    }

    public record Pagina(String titulo, String texto, Instant criadaEm, Instant mudadaEm) {
    }
}
