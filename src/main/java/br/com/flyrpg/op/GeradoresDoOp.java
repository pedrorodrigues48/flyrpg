package br.com.flyrpg.op;

import br.com.flyrpg.dados.FonteAleatoria;
import java.util.List;

/** Nomes, lugares, pistas e casos para o mestre improvisar. Os textos são originais do FlyRPG. */
public final class GeradoresDoOp {

    /** Os tipos que o mestre pode pedir. */
    public enum Tipo {
        NOME("Nome de pessoa"),
        TESTEMUNHA("Testemunha"),
        LUGAR("Lugar estranho"),
        PISTA("Pista"),
        CASO("Caso para investigar");

        private final String rotulo;

        Tipo(String rotulo) {
            this.rotulo = rotulo;
        }

        public String rotulo() {
            return rotulo;
        }
    }

    private static final List<String> NOME = List.of("Adriana", "Bruno", "Cecília", "Davi", "Edna", "Fábio", "Glória",
            "Heitor", "Ivone", "Jonas", "Kelly", "Leandro", "Marlene", "Nélson", "Odete", "Paulo", "Raquel", "Sérgio",
            "Teresa", "Wagner");
    private static final List<String> SOBRENOME = List.of("Amaral", "Barcelos", "Cordeiro", "Dutra", "Escobar", "Fontoura",
            "Goulart", "Lacerda", "Machado", "Nogueira", "Prates", "Siqueira", "Teixeira", "Vargas");

    private static final List<String> OFICIO = List.of("porteiro da noite", "enfermeira aposentada", "motorista de ônibus",
            "professora de história", "coveiro", "atendente de locadora", "radialista", "vendedor de fichas de telefone",
            "zelador da escola", "fotógrafa de casamentos");
    private static final List<String> JEITO = List.of("fala baixo e olha sempre para a mesma janela",
            "conta a mesma história com um detalhe diferente a cada vez", "não lembra de nada entre as três e as quatro da manhã",
            "pede para não anotarem o nome", "ri nos momentos errados", "guarda recortes de jornal que ninguém mais tem",
            "jura que o telefone tocou, mas a linha está cortada", "só responde depois de trancar a porta");

    private static final List<String> LUGAR = List.of("Uma casa de veraneio fechada", "O subsolo de um hospital desativado",
            "Uma estação de rádio no alto do morro", "Um cinema de rua com a sessão ainda passando",
            "A garagem de um prédio que não tem garagem na planta", "Um internato vazio nas férias",
            "Uma balsa parada no meio da represa", "O depósito de um museu do interior", "Um motel de beira de estrada");
    private static final List<String> DETALHE = List.of("onde todos os relógios pararam no mesmo minuto",
            "onde faz mais frio do que do lado de fora", "com marcas de unha pelo lado de dentro das portas",
            "onde alguém pôs a mesa para uma pessoa a mais", "com um corredor mais comprido na volta do que na ida",
            "onde o eco responde antes da pergunta", "com o chão recém-lavado e nenhum pano à vista",
            "onde nenhuma foto na parede mostra o rosto de ninguém");

    private static final List<String> PISTA = List.of("Uma fita cassete", "Um caderno escolar", "Um molho de chaves",
            "Uma fotografia de família", "Um recibo de penhor", "Uma agenda de telefones", "Um crachá de visitante",
            "Um bilhete de ônibus", "Uma receita médica");
    private static final List<String> O_QUE_TEM = List.of("com a data da semana que vem",
            "assinado por alguém que morreu há dez anos", "com um símbolo riscado até furar o papel",
            "ainda quente, como se tivesse saído do bolso agora", "com a letra de um dos investigadores",
            "em que falta justamente a página do dia do crime", "com um endereço que não existe no mapa",
            "enrolado num pano com terra vermelha");

    private static final List<String> O_QUE_HOUVE = List.of("Três moradores do mesmo prédio sonham com a mesma porta",
            "Um corpo aparece no lugar em que foi enterrado há um ano, sem sinal de terra revirada",
            "Uma turma inteira volta do passeio com um aluno a mais, e ninguém sabe dizer qual",
            "As ligações para a delegacia vêm de um orelhão que foi retirado da praça",
            "Um colecionador compra um quadro e some; no quadro há agora mais uma pessoa",
            "A cidade ficou sem luz por seis minutos, e em cada casa sumiu um espelho",
            "Um vídeo de aniversário mostra um convidado que ninguém convidou");
    private static final List<String> COMPLICACAO = List.of("a polícia já fechou o caso como acidente",
            "alguém está pagando para as testemunhas mudarem de cidade", "a única testemunha tem sete anos",
            "vai acontecer de novo em dois dias", "quem chamou os agentes não quer ser encontrado",
            "um jornalista chegou antes e sabe mais do que publica", "a família da vítima mente sobre a última noite");

    private GeradoresDoOp() {
    }

    public static String gerar(Tipo tipo, FonteAleatoria fonte) {
        return switch (tipo) {
            case NOME -> nome(fonte);
            case TESTEMUNHA -> nome(fonte) + ", " + escolher(OFICIO, fonte) + ": " + escolher(JEITO, fonte) + ".";
            case LUGAR -> escolher(LUGAR, fonte) + ", " + escolher(DETALHE, fonte) + ".";
            case PISTA -> escolher(PISTA, fonte) + ": " + escolher(O_QUE_TEM, fonte) + ".";
            case CASO -> escolher(O_QUE_HOUVE, fonte) + ". O problema: " + escolher(COMPLICACAO, fonte) + ".";
        };
    }

    private static String nome(FonteAleatoria fonte) {
        return escolher(NOME, fonte) + " " + escolher(SOBRENOME, fonte);
    }

    private static String escolher(List<String> lista, FonteAleatoria fonte) {
        return lista.get(fonte.rolar(lista.size()) - 1);
    }
}
