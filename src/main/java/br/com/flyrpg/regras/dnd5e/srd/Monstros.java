package br.com.flyrpg.regras.dnd5e.srd;

import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Monstro;
import java.util.List;
import java.util.Optional;

/**
 * Uma seleção dos monstros mais comuns do SRD 5.1 (nomes e textos em português, resumidos).
 * O bestiário completo entra no compêndio, na Etapa D.
 */
public final class Monstros {

    private static final List<Monstro> TODOS = List.of(
            monstro("rato-gigante", "Rato Gigante", "Pequeno", "Fera", "Sem alinhamento", 12, 7, "2d6", 30,
                    new Atributos(7, 15, 11, 2, 10, 4), "1/8",
                    "Faro Aguçado. Vantagem em testes de Sabedoria (Percepção) que dependam do olfato.\n\nMordida. Ataque corpo a corpo: +4 para acertar, alcance 1,5 m, um alvo. Dano: 1d4+2 perfurante."),
            monstro("kobold", "Kobold", "Pequeno", "Humanoide (kobold)", "Leal e mau", 12, 5, "2d6-2", 30,
                    new Atributos(7, 15, 9, 8, 7, 8), "1/8",
                    "Sensibilidade à Luz do Sol. Desvantagem em ataques e em testes de Percepção baseados na visão sob a luz do sol.\n\nTáticas de Matilha. Vantagem na jogada de ataque contra uma criatura se pelo menos um aliado do kobold, que não esteja incapacitado, estiver a 1,5 m dela.\n\nAdaga. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 1d4+2 perfurante.\n\nFunda. Ataque à distância: +4, alcance 9/36 m. Dano: 1d4+2 de concussão."),
            monstro("plebeu", "Plebeu", "Médio", "Humanoide (qualquer raça)", "Qualquer alinhamento", 10, 4, "1d8", 30,
                    new Atributos(10, 10, 10, 10, 10, 10), "0",
                    "Clava. Ataque corpo a corpo: +2, alcance 1,5 m. Dano: 1d4 de concussão."),
            monstro("cultista", "Cultista", "Médio", "Humanoide (qualquer raça)", "Qualquer alinhamento não bom", 12, 9, "2d8", 30,
                    new Atributos(11, 12, 10, 10, 11, 10), "1/8",
                    "Escuridão Devota. Vantagem em salvaguardas contra ser enfeitiçado ou amedrontado.\n\nCimitarra. Ataque corpo a corpo: +3, alcance 1,5 m. Dano: 1d6+1 cortante."),
            monstro("bandido", "Bandido", "Médio", "Humanoide (qualquer raça)", "Qualquer alinhamento não leal", 12, 11, "2d8+2", 30,
                    new Atributos(11, 12, 12, 10, 10, 10), "1/8",
                    "Cimitarra. Ataque corpo a corpo: +3, alcance 1,5 m. Dano: 1d6+1 cortante.\n\nBesta Leve. Ataque à distância: +3, alcance 24/96 m. Dano: 1d8+1 perfurante."),
            monstro("guarda", "Guarda", "Médio", "Humanoide (qualquer raça)", "Qualquer alinhamento", 16, 11, "2d8+2", 30,
                    new Atributos(13, 12, 12, 10, 11, 10), "1/8",
                    "Lança. Ataque corpo a corpo: +3, alcance 1,5 m, ou à distância 6/18 m. Dano: 1d6+1 perfurante, ou 1d8+1 se usada com as duas mãos em ataque corpo a corpo."),
            monstro("goblin", "Goblin", "Pequeno", "Humanoide (goblinoide)", "Neutro e mau", 15, 7, "2d6", 30,
                    new Atributos(8, 14, 10, 10, 8, 8), "1/4",
                    "Fuga Ágil. Como ação bônus em cada um de seus turnos, pode fazer a ação Desengajar ou Esconder.\n\nCimitarra. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 1d6+2 cortante.\n\nArco Curto. Ataque à distância: +4, alcance 24/96 m. Dano: 1d6+2 perfurante."),
            monstro("esqueleto", "Esqueleto", "Médio", "Morto-vivo", "Leal e mau", 13, 13, "2d8+4", 30,
                    new Atributos(10, 14, 15, 6, 8, 5), "1/4",
                    "Vulnerabilidade: dano de concussão. Imunidade: dano de veneno e a condição envenenado.\n\nEspada Curta. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 1d6+2 perfurante.\n\nArco Curto. Ataque à distância: +4, alcance 24/96 m. Dano: 1d6+2 perfurante."),
            monstro("zumbi", "Zumbi", "Médio", "Morto-vivo", "Neutro e mau", 8, 22, "3d8+9", 20,
                    new Atributos(13, 6, 16, 3, 6, 5), "1/4",
                    "Fortitude de Morto-Vivo. Se o dano o reduzir a 0 PV, faz uma salvaguarda de Constituição (CD 5 + o dano sofrido), a menos que o dano seja radiante ou um acerto crítico. Com sucesso, cai a 1 PV.\n\nPancada. Ataque corpo a corpo: +3, alcance 1,5 m. Dano: 1d6+1 de concussão."),
            monstro("lobo", "Lobo", "Médio", "Fera", "Sem alinhamento", 13, 11, "2d8+2", 40,
                    new Atributos(12, 15, 12, 3, 12, 6), "1/4",
                    "Audição e Faro Aguçados. Vantagem em testes de Percepção que dependam de audição ou olfato.\n\nTáticas de Matilha. Vantagem na jogada de ataque contra uma criatura se pelo menos um aliado do lobo, que não esteja incapacitado, estiver a 1,5 m dela.\n\nMordida. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 2d4+2 perfurante. Se o alvo for uma criatura, deve passar numa salvaguarda de Força CD 11 ou cai no chão."),
            monstro("gnoll", "Gnoll", "Médio", "Humanoide (gnoll)", "Caótico e mau", 15, 22, "5d8", 30,
                    new Atributos(14, 12, 11, 6, 10, 7), "1/2",
                    "Frenesi. Quando reduz uma criatura a 0 PV em combate corpo a corpo, pode usar uma ação bônus para se mover até metade do seu deslocamento e fazer um ataque de mordida.\n\nMordida. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 1d4+2 perfurante.\n\nLança. Ataque corpo a corpo: +4, alcance 1,5 m, ou à distância 6/18 m. Dano: 1d6+2 perfurante, ou 1d8+2 com as duas mãos."),
            monstro("orc", "Orc", "Médio", "Humanoide (orc)", "Caótico e mau", 13, 15, "2d8+6", 30,
                    new Atributos(16, 12, 16, 7, 11, 10), "1/2",
                    "Agressivo. Como ação bônus, pode se mover até seu deslocamento em direção a uma criatura hostil que consiga ver.\n\nMachado Grande. Ataque corpo a corpo: +5, alcance 1,5 m. Dano: 1d12+3 cortante.\n\nLança de Arremesso. Ataque corpo a corpo ou à distância: +5, alcance 1,5 m ou 9/36 m. Dano: 1d6+3 perfurante."),
            monstro("hobgoblin", "Hobgoblin", "Médio", "Humanoide (goblinoide)", "Leal e mau", 18, 11, "2d8+2", 30,
                    new Atributos(13, 12, 12, 10, 10, 9), "1/2",
                    "Vantagem Marcial. Uma vez por turno, causa 2d6 de dano extra a uma criatura que acertar com um ataque com arma, se um aliado dele, que não esteja incapacitado, estiver a 1,5 m dela.\n\nEspada Longa. Ataque corpo a corpo: +3, alcance 1,5 m. Dano: 1d8+1 cortante, ou 1d10+1 com as duas mãos.\n\nArco Longo. Ataque à distância: +3, alcance 45/180 m. Dano: 1d8+1 perfurante."),
            monstro("urso-pardo", "Urso-Pardo", "Grande", "Fera", "Sem alinhamento", 11, 34, "4d10+12", 40,
                    new Atributos(19, 10, 16, 2, 13, 7), "1",
                    "Olfato Aguçado. Vantagem em testes de Percepção que dependam do olfato.\n\nMultiataque. Faz dois ataques: um de mordida e um de garras.\n\nMordida. Ataque corpo a corpo: +6, alcance 1,5 m. Dano: 1d8+4 perfurante.\n\nGarras. Ataque corpo a corpo: +6, alcance 1,5 m. Dano: 2d6+4 cortante."),
            monstro("aranha-gigante", "Aranha Gigante", "Grande", "Fera", "Sem alinhamento", 14, 26, "4d10+4", 30,
                    new Atributos(14, 16, 12, 2, 11, 4), "1",
                    "Andar em Teias. Ignora restrições de movimento causadas por teias.\n\nMordida. Ataque corpo a corpo: +5, alcance 1,5 m. Dano: 1d8+3 perfurante, e o alvo faz uma salvaguarda de Constituição CD 11, sofrendo 2d8 de dano de veneno se falhar, ou metade se passar. Se o veneno reduzir o alvo a 0 PV, ele fica estável, mas envenenado por 1 hora e paralisado enquanto isso."),
            monstro("lobo-atroz", "Lobo Atroz", "Grande", "Fera", "Sem alinhamento", 14, 37, "5d10+10", 50,
                    new Atributos(17, 15, 15, 3, 12, 7), "1",
                    "Audição e Faro Aguçados. Vantagem em testes de Percepção que dependam de audição ou olfato.\n\nTáticas de Matilha. Vantagem na jogada de ataque contra uma criatura se pelo menos um aliado do lobo, que não esteja incapacitado, estiver a 1,5 m dela.\n\nMordida. Ataque corpo a corpo: +5, alcance 1,5 m. Dano: 2d6+3 perfurante. Se o alvo for uma criatura, deve passar numa salvaguarda de Força CD 13 ou cai no chão."),
            monstro("ogro", "Ogro", "Grande", "Gigante", "Caótico e mau", 11, 59, "7d10+21", 40,
                    new Atributos(19, 8, 16, 5, 7, 7), "2",
                    "Moca Grande. Ataque corpo a corpo: +6, alcance 1,5 m. Dano: 2d8+4 de concussão.\n\nLança de Arremesso. Ataque corpo a corpo ou à distância: +6, alcance 1,5 m ou 9/36 m. Dano: 2d6+4 perfurante."),
            monstro("urso-coruja", "Urso-Coruja", "Grande", "Monstruosidade", "Sem alinhamento", 13, 59, "7d10+21", 40,
                    new Atributos(20, 12, 17, 3, 12, 7), "3",
                    "Visão e Olfato Aguçados. Vantagem em testes de Percepção que dependam da visão ou do olfato.\n\nMultiataque. Faz dois ataques: um com o bico e um com as garras.\n\nBico. Ataque corpo a corpo: +7, alcance 1,5 m. Dano: 1d10+5 perfurante.\n\nGarras. Ataque corpo a corpo: +7, alcance 1,5 m. Dano: 2d8+5 cortante."),
            monstro("ghoul", "Carniçal", "Médio", "Morto-vivo", "Caótico e mau", 12, 22, "5d8", 30,
                    new Atributos(13, 15, 10, 7, 10, 6), "1",
                    "Imunidade: veneno e a condição envenenado. Não pode ser enfeitiçado nem sofrer exaustão.\n\nMordida. Ataque corpo a corpo: +2, alcance 1,5 m. Dano: 2d6+2 perfurante.\n\nGarras. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 2d4+2 cortante. Se o alvo não for um morto-vivo, faz uma salvaguarda de Constituição CD 10 ou fica paralisado por 1 minuto, repetindo a salvaguarda ao fim de cada turno seu."),
            monstro("bugbear", "Bugbear", "Médio", "Humanoide (goblinoide)", "Caótico e mau", 16, 27, "5d8+5", 30,
                    new Atributos(15, 14, 13, 8, 11, 9), "1",
                    "Bruto. Uma arma corpo a corpo causa um dado de dano extra da própria arma quando ele acerta com ela (já incluído no ataque).\n\nAtaque Surpresa. Se surpreender uma criatura e acertá-la no primeiro round do combate, o alvo sofre 2d6 de dano extra.\n\nMaça Estrela. Ataque corpo a corpo: +4, alcance 1,5 m. Dano: 2d8+2 perfurante.\n\nLança de Arremesso. Ataque corpo a corpo ou à distância: +4, alcance 1,5 m ou 9/36 m. Dano: 2d6+2 perfurante."),
            monstro("troll", "Troll", "Grande", "Gigante", "Caótico e mau", 15, 84, "8d10+40", 30,
                    new Atributos(18, 13, 20, 7, 9, 7), "5",
                    "Olfato Aguçado. Vantagem em testes de Percepção que dependam do olfato.\n\nRegeneração. Recupera 10 PV no início de cada turno. Se sofrer dano ácido ou de fogo, esta característica não funciona no início do próximo turno dele. Só morre se começar o turno com 0 PV e não se regenerar.\n\nMultiataque. Faz três ataques: um de mordida e dois de garras.\n\nMordida. Ataque corpo a corpo: +7, alcance 1,5 m. Dano: 1d6+4 perfurante.\n\nGarras. Ataque corpo a corpo: +7, alcance 1,5 m. Dano: 2d6+4 cortante."));

    private Monstros() {
    }

    /** Do mais fraco ao mais forte, por nível de desafio. */
    public static List<Monstro> todos() {
        return TODOS;
    }

    public static Optional<Monstro> porCodigo(String codigo) {
        return TODOS.stream().filter(m -> m.codigo().equals(codigo)).findFirst();
    }

    private static Monstro monstro(String codigo, String nome, String tamanho, String tipo, String alinhamento,
                                   int ca, int pv, String dadosDeVida, int deslocamento, Atributos atributos,
                                   String nd, String acoes) {
        return new Monstro(codigo, nome, tamanho, tipo, alinhamento, ca, pv, dadosDeVida, deslocamento, atributos, nd,
                acoes);
    }
}
