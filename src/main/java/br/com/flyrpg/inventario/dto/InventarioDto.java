package br.com.flyrpg.inventario.dto;

import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.EstadoDeCarga;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import java.util.List;

/**
 * O inventário como a API mostra. Os pesos já vêm na unidade pedida (kg ou lb).
 *
 * @param peso o peso total, contando as moedas (50 moedas pesam 1 lb)
 */
public record InventarioDto(List<Linha> itens, Bolsa bolsa, long valorEmPc, UnidadeDePeso unidade,
                            Peso peso, CargaDto carga, String armaduraVestida, boolean escudo) {

    public record Linha(String codigo, String nome, CategoriaDeItem categoria, int quantidade,
                        double pesoUnitario, double pesoTotal, boolean vestido) {
    }

    public record Peso(double valor, String texto) {
    }

    /**
     * @param deslocamento o deslocamento da ficha depois da carga (só muda na regra variante)
     */
    public record CargaDto(EstadoDeCarga estado, double capacidade, double limiteDeEmpurrar, double cabeAinda,
                           int deslocamento, boolean desvantagem, boolean regraVariante) {
    }
}
