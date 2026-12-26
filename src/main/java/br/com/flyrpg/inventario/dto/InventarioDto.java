package br.com.flyrpg.inventario.dto;

import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.EstadoDeCarga;
import br.com.flyrpg.regras.dnd5e.GrupoDeItem;
import br.com.flyrpg.regras.dnd5e.ItemMagico;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import java.util.List;

/**
 * O inventário como a API mostra. Os pesos já vêm na unidade pedida (kg ou lb).
 *
 * @param peso            o peso total, contando as moedas (50 moedas pesam 1 lb)
 * @param armaduraVestida o código da armadura de corpo em uso, ou null
 */
public record InventarioDto(List<Linha> itens, Bolsa bolsa, long valorEmPc, UnidadeDePeso unidade,
                            Peso peso, CargaDto carga, String armaduraVestida, boolean escudo, Sintonias sintonias) {

    /**
     * @param vestido     se está em uso: vestido, empunhado ou carregado do jeito que ele pede
     * @param usavel      se pôr em uso muda alguma coisa (uma corda, não)
     * @param sintonizado se está sintonizado
     * @param magico      null quando o item é comum
     * @param pacote      se tem itens dentro, para tirar
     * @param cargas      null quando o item não tem cargas
     */
    public record Linha(String codigo, String nome, CategoriaDeItem categoria, int quantidade,
                        double pesoUnitario, double pesoTotal, boolean vestido, boolean usavel, boolean sintonizado,
                        GrupoDeItem grupo, String descricao, ItemMagico magico, List<Efeito> efeitos, boolean pacote,
                        CargasDto cargas) {
    }

    /** @param recarga o que volta ao amanhecer: "1d6+1", "TODAS" ou null se não volta sozinho */
    public record CargasDto(int restantes, int total, String recarga) {
    }

    public record Peso(double valor, String texto) {
    }

    public record Sintonias(int usadas, int maximo) {
    }

    /**
     * @param deslocamento o deslocamento da ficha depois da carga (só muda na regra variante)
     */
    public record CargaDto(EstadoDeCarga estado, double capacidade, double limiteDeEmpurrar, double cabeAinda,
                           int deslocamento, boolean desvantagem, boolean regraVariante) {
    }
}
