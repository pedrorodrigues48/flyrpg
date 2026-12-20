package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.CategoriaDeItem.ARMA;
import static br.com.flyrpg.regras.dnd5e.CategoriaDeItem.EQUIPAMENTO;
import static br.com.flyrpg.regras.dnd5e.CategoriaDeItem.MUNICAO;
import static br.com.flyrpg.regras.dnd5e.Moeda.PC;
import static br.com.flyrpg.regras.dnd5e.Moeda.PO;
import static br.com.flyrpg.regras.dnd5e.Moeda.PP;

import java.util.List;
import java.util.Optional;

import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Moeda;
import br.com.flyrpg.regras.dnd5e.Preco;

/**
 * Equipamento de aventura e armas comuns do SRD 5.1, com preço e peso (em libras).
 * As armas ainda sem dano: isso vem quando a ficha calcular ataques.
 */
public final class Equipamentos {

    // Equipamento de aventura
    public static final Item MOCHILA = item("mochila", "Mochila", EQUIPAMENTO, 5, 2, PO);
    public static final Item SACO_DE_DORMIR = item("saco-de-dormir", "Saco de dormir", EQUIPAMENTO, 7, 1, PO);
    public static final Item CORDA_DE_CANHAMO = item("corda-de-canhamo", "Corda de cânhamo (15 m)", EQUIPAMENTO, 10, 1, PO);
    public static final Item CORDA_DE_SEDA = item("corda-de-seda", "Corda de seda (15 m)", EQUIPAMENTO, 5, 10, PO);
    public static final Item RACAO = item("racao", "Ração (1 dia)", EQUIPAMENTO, 2, 5, PP);
    public static final Item CANTIL = item("cantil", "Cantil (cheio)", EQUIPAMENTO, 5, 2, PP);
    public static final Item TOCHA = item("tocha", "Tocha", EQUIPAMENTO, 1, 1, PC);
    public static final Item ESTOJO_DE_FOGO = item("estojo-de-fogo", "Estojo de fogo", EQUIPAMENTO, 1, 5, PP);
    public static final Item KIT_DE_REFEICAO = item("kit-de-refeicao", "Kit de refeição", EQUIPAMENTO, 1, 2, PP);
    public static final Item LANTERNA_COBERTA = item("lanterna-coberta", "Lanterna coberta", EQUIPAMENTO, 2, 5, PO);
    public static final Item OLEO = item("oleo", "Óleo (frasco)", EQUIPAMENTO, 1, 1, PP);
    public static final Item PE_DE_CABRA = item("pe-de-cabra", "Pé de cabra", EQUIPAMENTO, 5, 2, PO);
    public static final Item MARTELO = item("martelo", "Martelo", EQUIPAMENTO, 3, 1, PO);
    public static final Item PITAO = item("pitao", "Pitão", EQUIPAMENTO, 0.25, 5, PC);
    public static final Item ALGIBEIRA = item("algibeira", "Algibeira", EQUIPAMENTO, 1, 5, PP);
    public static final Item VELA = item("vela", "Vela", EQUIPAMENTO, 0, 1, PC);
    public static final Item KIT_DE_CURANDEIRO = item("kit-de-curandeiro", "Kit de curandeiro", EQUIPAMENTO, 3, 5, PO);
    public static final Item POCAO_DE_CURA = item("pocao-de-cura", "Poção de cura", EQUIPAMENTO, 0.5, 50, PO);
    public static final Item FERRAMENTAS_DE_LADRAO = item("ferramentas-de-ladrao", "Ferramentas de ladrão", EQUIPAMENTO, 1, 25, PO);
    public static final Item AMULETO_SAGRADO = item("amuleto-sagrado", "Símbolo sagrado (amuleto)", EQUIPAMENTO, 1, 5, PO);
    public static final Item GRIMORIO = item("grimorio", "Grimório", EQUIPAMENTO, 3, 50, PO);
    public static final Item BOLSA_DE_COMPONENTES = item("bolsa-de-componentes", "Bolsa de componentes", EQUIPAMENTO, 2, 25, PO);

    // Armas simples
    public static final Item ADAGA = item("adaga", "Adaga", ARMA, 1, 2, PO);
    public static final Item CLAVA = item("clava", "Clava", ARMA, 2, 1, PP);
    public static final Item MACA = item("maca", "Maça", ARMA, 4, 5, PO);
    public static final Item BORDAO = item("bordao", "Bordão", ARMA, 4, 2, PP);
    public static final Item LANCA = item("lanca", "Lança", ARMA, 3, 1, PO);
    public static final Item MACHADINHA = item("machadinha", "Machadinha", ARMA, 2, 5, PO);
    public static final Item ARCO_CURTO = item("arco-curto", "Arco curto", ARMA, 2, 25, PO);
    public static final Item BESTA_LEVE = item("besta-leve", "Besta leve", ARMA, 5, 25, PO);

    // Armas marciais
    public static final Item ESPADA_CURTA = item("espada-curta", "Espada curta", ARMA, 2, 10, PO);
    public static final Item ESPADA_LONGA = item("espada-longa", "Espada longa", ARMA, 3, 15, PO);
    public static final Item ESPADA_GRANDE = item("espada-grande", "Espada grande", ARMA, 6, 50, PO);
    public static final Item RAPIEIRA = item("rapieira", "Rapieira", ARMA, 2, 25, PO);
    public static final Item MACHADO_DE_BATALHA = item("machado-de-batalha", "Machado de batalha", ARMA, 4, 10, PO);
    public static final Item MACHADO_GRANDE = item("machado-grande", "Machado grande", ARMA, 7, 30, PO);
    public static final Item MARTELO_DE_GUERRA = item("martelo-de-guerra", "Martelo de guerra", ARMA, 2, 15, PO);
    public static final Item ARCO_LONGO = item("arco-longo", "Arco longo", ARMA, 2, 50, PO);

    // Munição
    public static final Item FLECHAS = item("flechas", "Flechas (20)", MUNICAO, 1, 1, PO);
    public static final Item VIROTES = item("virotes", "Virotes (20)", MUNICAO, 1.5, 1, PO);

    private static final List<Item> TODOS = List.of(
            MOCHILA, SACO_DE_DORMIR, CORDA_DE_CANHAMO, CORDA_DE_SEDA, RACAO, CANTIL, TOCHA, ESTOJO_DE_FOGO,
            KIT_DE_REFEICAO, LANTERNA_COBERTA, OLEO, PE_DE_CABRA, MARTELO, PITAO, ALGIBEIRA, VELA,
            KIT_DE_CURANDEIRO, POCAO_DE_CURA, FERRAMENTAS_DE_LADRAO, AMULETO_SAGRADO, GRIMORIO, BOLSA_DE_COMPONENTES,
            ADAGA, CLAVA, MACA, BORDAO, LANCA, MACHADINHA, ARCO_CURTO, BESTA_LEVE,
            ESPADA_CURTA, ESPADA_LONGA, ESPADA_GRANDE, RAPIEIRA, MACHADO_DE_BATALHA, MACHADO_GRANDE,
            MARTELO_DE_GUERRA, ARCO_LONGO,
            FLECHAS, VIROTES);

    private Equipamentos() {
    }

    public static List<Item> todos() {
        return TODOS;
    }

    public static Optional<Item> porCodigo(String codigo) {
        return TODOS.stream().filter(i -> i.codigo().equals(codigo)).findFirst();
    }

    private static Item item(String codigo, String nome, CategoriaDeItem categoria,
                             double pesoEmLibras, int preco, Moeda moeda) {
        return new Item(codigo, nome, categoria, pesoEmLibras, Preco.de(preco, moeda));
    }
}
