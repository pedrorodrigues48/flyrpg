package br.com.flyrpg.regras.dnd5e;

/**
 * Uma armadura (ou escudo) do SRD.
 *
 * @param caBase                  CA da armadura; no escudo é o bônus (+2)
 * @param forcaMinima             FOR mínima pra não perder 10 de deslocamento (0 = nenhuma)
 * @param desvantagemEmFurtividade se atrapalha a Furtividade
 * @param peso                    em libras, como no SRD
 */
public record Armadura(String codigo, String nome, TipoDeArmadura tipo, int caBase,
                       int forcaMinima, boolean desvantagemEmFurtividade, double peso) {

    /** Regra: leve soma toda a DES, média soma no máximo +2, pesada não soma. */
    public int caCom(int modificadorDeDestreza) {
        return switch (tipo) {
            case LEVE -> caBase + modificadorDeDestreza;
            case MEDIA -> caBase + Math.min(modificadorDeDestreza, 2);
            case PESADA -> caBase;
            case ESCUDO -> throw new IllegalStateException("Escudo não é armadura de corpo");
        };
    }
}
