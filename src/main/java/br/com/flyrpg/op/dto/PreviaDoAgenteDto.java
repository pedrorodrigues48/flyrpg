package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.CriacaoDeAgente;
import br.com.flyrpg.regras.op.FichaDoAgente;
import java.util.List;

/**
 * A ficha tomando forma. O que ainda não dá para calcular vem null.
 *
 * @param pontosDeAtributo quantos faltam distribuir; negativo se passou
 * @param peritas          quantas do Perito escolher
 * @param rituais          quantos escolher
 * @param faltam           o que impede de criar agora
 */
public record PreviaDoAgenteDto(int pontosDeAtributo, List<String> errosDeAtributo, CriacaoDeAgente.Pericias pericias, int peritas, int rituais,
                                boolean pedePoderParanormal, FichaDoAgente ficha, List<String> faltam) {
}
