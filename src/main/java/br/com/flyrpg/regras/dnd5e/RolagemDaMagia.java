package br.com.flyrpg.regras.dnd5e;

/**
 * Uma das coisas que a magia rola, e como ela cresce.
 *
 * @param dados        o valor no círculo da magia (ou no nível 1, se é truque): "8d6", "1d4+4" ou só "70"
 * @param aMais        o que soma a cada passo; null se não cresce
 * @param aCada        de quantos em quantos círculos soma (Arma Espiritual: a cada 2)
 * @param somaAtributo se soma o modificador do atributo de conjuração
 * @param tipo         null quando não é dano ou quando depende (da cor, da arma, da escolha)
 */
public record RolagemDaMagia(OQue oQue, String dados, String aMais, int aCada, boolean somaAtributo, TipoDeDano tipo) {

    /** PV_AFETADOS: quantos pontos de vida de criaturas a magia alcança (Sono). */
    public enum OQue { DANO, CURA, PV_TEMPORARIOS, PV_MAXIMOS, PV_AFETADOS }

    public RolagemDaMagia {
        oQue = oQue == null ? OQue.DANO : oQue;
        aMais = aMais == null || aMais.isBlank() ? null : aMais.strip();
        aCada = aCada == 0 ? 1 : aCada;
        if (dados == null || dados.isBlank()) {
            throw new IllegalArgumentException("Informe os dados da magia, como 2d6");
        }
        if (aCada < 1 || aCada > 9) {
            throw new IllegalArgumentException("A magia cresce a cada 1 a 9 círculos");
        }
        dados = dados.strip();
        Dano.conferir(dados);
        if (aMais != null) {
            Dano.conferir(aMais);
        }
        // O pior caso: do 1º ao 9º círculo, com acerto crítico. Assim nunca falha na hora de conjurar.
        Dano.conferir(Dano.critico(aMais == null ? dados : Dano.juntar(dados, aMais, 8 / aCada)));
    }

    /** @param modificador do atributo de conjuração */
    public String expressao(int passos, int modificador) {
        String crescida = aMais == null ? dados : Dano.juntar(dados, aMais, passos / aCada);
        return somaAtributo ? Dano.somar(crescida, modificador) : crescida;
    }
}
