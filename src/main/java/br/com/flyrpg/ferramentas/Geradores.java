package br.com.flyrpg.ferramentas;

import br.com.flyrpg.dados.FonteAleatoria;
import java.util.List;

/** Geradores de nomes, tavernas e ganchos de aventura. Os textos são originais do FlyRPG. */
public final class Geradores {

    /** Os tipos que o mestre pode pedir. */
    public enum Tipo {
        NOME_HUMANO("Nome humano"),
        NOME_ANAO("Nome de anão"),
        NOME_ELFO("Nome de elfo"),
        NOME_HALFLING("Nome de halfling"),
        NOME_ORC("Nome de orc"),
        TAVERNA("Taverna"),
        GANCHO("Gancho de aventura");

        private final String rotulo;

        Tipo(String rotulo) {
            this.rotulo = rotulo;
        }

        public String rotulo() {
            return rotulo;
        }
    }

    private static final List<String> HUMANO_NOME = List.of("Aldric", "Berta", "Cassian", "Dalila", "Edmund", "Fiora",
            "Gaspar", "Helena", "Isidro", "Joana", "Kael", "Lúcia", "Mateus", "Nara", "Osvaldo", "Priscila", "Quirino",
            "Rosa", "Tomás", "Valéria");
    private static final List<String> HUMANO_SOBRENOME = List.of("da Colina", "Ferraz", "do Vale", "Moinho", "Corvalho",
            "Pedrosa", "Rios", "Salgueiro", "Tavares", "Vento-Norte", "Alvorada", "Ribeira");

    private static final List<String> ANAO_NOME = List.of("Brundar", "Dolgrim", "Grelda", "Hjalmar", "Kazra", "Morgram",
            "Nilda", "Orsik", "Thorga", "Ulfgar", "Vistra", "Bruni");
    private static final List<String> ANAO_CLA = List.of("Martelo-de-Ferro", "Barba-de-Cobre", "Punho-de-Pedra",
            "Forja-Funda", "Veio-de-Prata", "Escudo-Quebrado", "Rocha-Viva", "Ombro-de-Granito");

    private static final List<String> ELFO_NOME = List.of("Aelindra", "Caladon", "Elenwë", "Faelar", "Ilmarë", "Laurë",
            "Miriel", "Nuvian", "Sylvar", "Thalion", "Vaeril", "Yavanna");
    private static final List<String> ELFO_FAMILIA = List.of("Folha-Dourada", "Luz-da-Aurora", "Passo-Silente",
            "Canto-do-Rio", "Sombra-de-Prata", "Estrela-da-Manhã", "Vento-nas-Copas", "Lua-Alta");

    private static final List<String> HALFLING_NOME = List.of("Bento", "Cora", "Dino", "Eldo", "Fulgêncio", "Gema",
            "Hilda", "Lino", "Mirta", "Pipo", "Rosália", "Tobias");
    private static final List<String> HALFLING_FAMILIA = List.of("Pé-Ligeiro", "Boa-Mesa", "Colina-Verde", "Trigal",
            "Pão-Quente", "Tocadoce", "Casca-de-Nogueira", "Rio-Manso");

    private static final List<String> ORC_NOME = List.of("Grakk", "Ushra", "Dorgul", "Mogra", "Zurg", "Kharn", "Brutha",
            "Ogrim", "Shaka", "Thok", "Vargul", "Ruzza");
    private static final List<String> ORC_ALCUNHA = List.of("Quebra-Ossos", "Dente-Torto", "Olho-Vermelho", "Punho-Pesado",
            "Rasga-Escudos", "Sangue-Frio", "Lança-Rápida", "Grito-de-Guerra");

    private static final List<String> TAVERNA_ARTIGO_E_ANIMAL = List.of("O Javali Dourado", "A Coruja Sonolenta",
            "O Corvo Zombeteiro", "A Raposa Faminta", "O Urso Dançarino", "O Gato Preto", "O Lobo Cinzento",
            "A Cabra Teimosa");
    private static final List<String> TAVERNA_OBJETO = List.of("Caneca Quebrada", "Barril Furado", "Lanterna Apagada",
            "Machado Enferrujado", "Escudo Amassado", "Chave Torta", "Sino Rachado", "Pena Dourada");
    private static final List<String> TAVERNA_FRASE = List.of("Descanso do Viajante", "Última Parada", "Fim da Estrada",
            "Refúgio do Mercenário", "Porto Seguro", "Tigela Cheia");
    private static final List<String> TAVERNA_DETALHE = List.of(
            "o dono é um ex-aventureiro que não conta como perdeu o braço",
            "a cerveja é ruim, mas o ensopado é famoso em três vilas",
            "um bardo sempre toca a mesma música, e ninguém sabe por quê",
            "há uma mesa reservada ao fundo que ninguém nunca vê ocupada",
            "o teto goteja, e o dono jura que é de propósito",
            "uma cabeça de monstro empalhada vigia o salão",
            "o cardápio muda conforme o que os caçadores trouxeram");

    private static final List<String> GANCHO_QUEM = List.of("Um mercador assustado", "Uma sacerdotisa idosa",
            "O capitão da guarda", "Uma criança sozinha", "Um nobre arruinado", "Um velho mapeador", "Uma curandeira",
            "Um mensageiro ferido");
    private static final List<String> GANCHO_PEDIDO = List.of("pede escolta até", "implora que alguém recupere um objeto em",
            "oferece ouro para descobrir o que aconteceu em", "avisa que algo desperta sob", "precisa de provas contra um rival em",
            "quer que alguém encontre os desaparecidos de");
    private static final List<String> GANCHO_LUGAR = List.of("uma mina abandonada", "o cemitério da vila", "um farol à beira do penhasco",
            "as ruínas de um forte", "um pântano de névoa densa", "a cripta sob o templo", "uma torre de mago em ruínas",
            "o desfiladeiro das águias");
    private static final List<String> GANCHO_COMPLICACAO = List.of("mas alguém já chegou lá primeiro",
            "mas o contratante esconde um segredo", "mas o tempo está acabando: tudo precisa ser feito em três dias",
            "mas a região está dominada por uma facção rival", "mas o mapa que existe está errado",
            "mas quem pede é o verdadeiro culpado");

    private Geradores() {
    }

    /** Gera um resultado do tipo pedido, sorteando com a fonte dada. */
    public static String gerar(Tipo tipo, FonteAleatoria fonte) {
        return switch (tipo) {
            case NOME_HUMANO -> escolher(HUMANO_NOME, fonte) + " " + escolher(HUMANO_SOBRENOME, fonte);
            case NOME_ANAO -> escolher(ANAO_NOME, fonte) + " " + escolher(ANAO_CLA, fonte);
            case NOME_ELFO -> escolher(ELFO_NOME, fonte) + " " + escolher(ELFO_FAMILIA, fonte);
            case NOME_HALFLING -> escolher(HALFLING_NOME, fonte) + " " + escolher(HALFLING_FAMILIA, fonte);
            case NOME_ORC -> escolher(ORC_NOME, fonte) + " " + escolher(ORC_ALCUNHA, fonte);
            case TAVERNA -> taverna(fonte);
            case GANCHO -> escolher(GANCHO_QUEM, fonte) + " " + escolher(GANCHO_PEDIDO, fonte) + " "
                    + escolher(GANCHO_LUGAR, fonte) + ", " + escolher(GANCHO_COMPLICACAO, fonte) + ".";
        };
    }

    private static String taverna(FonteAleatoria fonte) {
        String nome = switch (fonte.rolar(3)) {
            case 1 -> escolher(TAVERNA_ARTIGO_E_ANIMAL, fonte);
            case 2 -> "A " + escolher(TAVERNA_OBJETO, fonte);
            default -> "O " + escolher(TAVERNA_FRASE, fonte);
        };
        return nome + ": " + escolher(TAVERNA_DETALHE, fonte) + ".";
    }

    private static String escolher(List<String> lista, FonteAleatoria fonte) {
        return lista.get(fonte.rolar(lista.size()) - 1);
    }
}
