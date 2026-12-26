package br.com.flyrpg.regras.op;

/**
 * O que uma origem, um poder, uma trilha ou um item muda sozinho na ficha.
 *
 * @param cada  de quanto em quanto o valor conta; null é uma vez só
 * @param alvo  a perícia ou a proficiência; null nos outros tipos
 */
public record Efeito(Tipo tipo, int valor, Cada cada, String alvo) {

    public enum Tipo {
        PV("PV máximo"),
        PE("PE máximo"),
        SANIDADE("Sanidade máxima"),
        DEFESA("Defesa"),
        DESLOCAMENTO("Deslocamento, em metros"),
        LIMITE_DE_PE("PE por turno"),
        DT_DE_RITUAL("DT dos rituais"),
        PERICIA("Uma perícia"),
        RESISTENCIAS("Fortitude, Reflexos e Vontade"),
        CARGA("Espaços para carregar"),
        DANO_CORPO_A_CORPO("Dano corpo a corpo"),
        DANO_COM_DISPARO("Dano com armas de disparo"),
        DANO_COM_FOGO("Dano com armas de fogo"),
        MARGEM_DE_AMEACA("Margem de ameaça"),
        MARGEM_CORPO_A_CORPO("Margem de ameaça corpo a corpo"),
        PROFICIENCIA("Saber usar"),
        // Estes só o que já vem no FlyRPG usa: são regras de uma habilidade só
        SANIDADE_PELA_METADE(null),
        CARGA_COM_INTELECTO(null),
        DEFESA_COM_PROTECAO_PESADA(null),
        DADO_A_MAIS_CORPO_A_CORPO(null);

        private final String nome;

        Tipo(String nome) {
            this.nome = nome;
        }

        /** Como aparece para quem cria; null nos que não dá para escolher. */
        public String nome() {
            return nome;
        }
    }

    public enum Cada {
        /** A cada passo de NEX, contando o primeiro. */
        POR_NEX,
        /** Nos passos ímpares: 5%, 15%, 25%... */
        POR_NEX_IMPAR
    }

    /** Quanto vale neste passo de NEX. */
    public int valorNo(int passo) {
        return cada == null ? valor : cada == Cada.POR_NEX ? valor * passo : valor * ((passo + 1) / 2);
    }
}
