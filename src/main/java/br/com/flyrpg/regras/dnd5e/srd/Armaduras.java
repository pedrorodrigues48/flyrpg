package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.TipoDeArmadura.ESCUDO;
import static br.com.flyrpg.regras.dnd5e.TipoDeArmadura.LEVE;
import static br.com.flyrpg.regras.dnd5e.TipoDeArmadura.MEDIA;
import static br.com.flyrpg.regras.dnd5e.TipoDeArmadura.PESADA;

import java.util.List;
import java.util.Optional;

import br.com.flyrpg.regras.dnd5e.Armadura;

/** As armaduras do SRD 5.1 (CC-BY 4.0). Peso em libras. */
public final class Armaduras {

    public static final Armadura ACOLCHOADA = new Armadura("acolchoada", "Acolchoada", LEVE, 11, 0, true, 8);
    public static final Armadura COURO = new Armadura("couro", "Couro", LEVE, 11, 0, false, 10);
    public static final Armadura COURO_BATIDO = new Armadura("couro-batido", "Couro Batido", LEVE, 12, 0, false, 13);

    public static final Armadura GIBAO_DE_PELES = new Armadura("gibao-de-peles", "Gibão de Peles", MEDIA, 12, 0, false, 12);
    public static final Armadura CAMISAO_DE_MALHA = new Armadura("camisao-de-malha", "Camisão de Malha", MEDIA, 13, 0, false, 20);
    public static final Armadura BRUNEA = new Armadura("brunea", "Brunea", MEDIA, 14, 0, true, 45);
    public static final Armadura PEITORAL = new Armadura("peitoral", "Peitoral", MEDIA, 14, 0, false, 20);
    public static final Armadura MEIA_ARMADURA = new Armadura("meia-armadura", "Meia-Armadura", MEDIA, 15, 0, true, 40);

    public static final Armadura COTA_DE_ANEIS = new Armadura("cota-de-aneis", "Cota de Anéis", PESADA, 14, 0, true, 40);
    public static final Armadura COTA_DE_MALHA = new Armadura("cota-de-malha", "Cota de Malha", PESADA, 16, 13, true, 55);
    public static final Armadura COTA_DE_TALAS = new Armadura("cota-de-talas", "Cota de Talas", PESADA, 17, 15, true, 60);
    public static final Armadura PLACAS = new Armadura("placas", "Placas", PESADA, 18, 15, true, 65);

    public static final Armadura ESCUDO_SIMPLES = new Armadura("escudo", "Escudo", ESCUDO, 2, 0, false, 6);

    private static final List<Armadura> TODAS = List.of(
            ACOLCHOADA, COURO, COURO_BATIDO,
            GIBAO_DE_PELES, CAMISAO_DE_MALHA, BRUNEA, PEITORAL, MEIA_ARMADURA,
            COTA_DE_ANEIS, COTA_DE_MALHA, COTA_DE_TALAS, PLACAS,
            ESCUDO_SIMPLES);

    private Armaduras() {
    }

    public static List<Armadura> todas() {
        return TODAS;
    }

    public static Optional<Armadura> porCodigo(String codigo) {
        return TODAS.stream().filter(a -> a.codigo().equals(codigo)).findFirst();
    }
}
