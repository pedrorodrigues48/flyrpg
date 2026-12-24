package br.com.flyrpg.regras.dnd5e;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import br.com.flyrpg.regras.dnd5e.Ficha.Bonus;
import br.com.flyrpg.regras.dnd5e.Ficha.ValorDeAtributo;

/** Faz todas as contas da ficha a partir das escolhas do personagem. */
public final class CalculadoraDeFicha {

    public Ficha calcular(DadosDaFicha dados) {
        Atributos atributos = dados.atributosComEfeitos();
        int proficiencia = dados.bonusDeProficiencia();

        Map<Atributo, ValorDeAtributo> valores = new EnumMap<>(Atributo.class);
        Map<Atributo, Bonus> salvaguardas = new EnumMap<>(Atributo.class);
        int emTodasAsSalvaguardas = comModificadorDeAtributo(dados, atributos);
        for (Atributo atributo : Atributo.values()) {
            int modificador = atributos.modificador(atributo);
            valores.put(atributo, new ValorDeAtributo(atributos.valor(atributo), modificador,
                    modificador + dados.meiaProficiencia(atributo)));
            // Regra: salvaguarda = modificador + proficiência, se a classe der proficiência nela.
            boolean proficiente = dados.proficiente(atributo);
            salvaguardas.put(atributo, new Bonus(modificador + (proficiente ? proficiencia : 0)
                    + dados.soma(TipoDeEfeito.SALVAGUARDA, atributo) + emTodasAsSalvaguardas, proficiente, false));
        }

        Map<Pericia, Bonus> pericias = new EnumMap<>(Pericia.class);
        for (Pericia pericia : Pericia.values()) {
            pericias.put(pericia, bonusDePericia(dados, atributos, pericia, proficiencia));
        }

        return new Ficha(
                dados.nivel(),
                proficiencia,
                valores,
                salvaguardas,
                pericias,
                10 + pericias.get(Pericia.PERCEPCAO).valor(),
                valores.get(Atributo.DESTREZA).teste() + dados.soma(TipoDeEfeito.INICIATIVA, null),
                classeDeArmadura(dados),
                pvMaximo(dados),
                deslocamento(dados),
                dados.armadura() != null && dados.armadura().desvantagemEmFurtividade(),
                resistencias(dados),
                dados.soma(TipoDeEfeito.ATAQUE_DE_MAGIA, null),
                dados.soma(TipoDeEfeito.CD_DE_MAGIA, null));
    }

    /** Regra: a Aura de Proteção soma o modificador de CAR, no mínimo +1. */
    private static int comModificadorDeAtributo(DadosDaFicha dados, Atributos atributos) {
        return dados.efeitos().stream().filter(e -> e.tipo() == TipoDeEfeito.SALVAGUARDAS_COM_ATRIBUTO)
                .mapToInt(e -> Math.max(1, atributos.modificador(Atributo.valueOf(e.alvo())))).max().orElse(0);
    }

    private static Set<TipoDeDano> resistencias(DadosDaFicha dados) {
        Set<TipoDeDano> resistencias = new TreeSet<>();
        dados.efeitos().stream().filter(e -> e.tipo() == TipoDeEfeito.RESISTENCIA)
                .forEach(e -> resistencias.add(TipoDeDano.valueOf(e.alvo())));
        return resistencias;
    }

    /** Regra: perícia = modificador + proficiência; com especialização, a proficiência conta duas vezes. */
    private Bonus bonusDePericia(DadosDaFicha dados, Atributos atributos, Pericia pericia, int proficiencia) {
        boolean proficiente = dados.proficiente(pericia);
        boolean especialista = dados.especialidades().contains(pericia);
        int valor = atributos.modificador(pericia.atributo()) + dados.soma(TipoDeEfeito.PERICIA, pericia);
        valor += proficiente ? proficiencia : dados.meiaProficiencia(pericia.atributo());
        if (especialista) {
            valor += proficiencia;
        }
        return new Bonus(valor, proficiente, especialista);
    }

    /**
     * Regras da CA:
     * sem armadura = 10 + DES (Bárbaro soma CON; Monge soma SAB se também estiver sem escudo);
     * com armadura, ver {@link Armadura#caCom(int)}; escudo soma +2.
     * Quem tem mais de um jeito de calcular a CA sem armadura usa o melhor.
     */
    int classeDeArmadura(DadosDaFicha dados) {
        Atributos atributos = dados.atributosComEfeitos();
        int destreza = atributos.modificador(Atributo.DESTREZA);
        int ca;
        if (dados.armadura() != null) {
            ca = dados.armadura().caCom(destreza);
        } else if (defesaSemArmadura(dados, "barbaro")) {
            ca = 10 + destreza + atributos.modificador(Atributo.CONSTITUICAO);
        } else if (defesaSemArmadura(dados, "monge") && !dados.escudo()) {
            ca = 10 + destreza + atributos.modificador(Atributo.SABEDORIA);
        } else {
            ca = 10 + destreza;
        }
        if (dados.armadura() == null) {
            for (Efeito efeito : dados.efeitos()) {
                if (efeito.tipo() == TipoDeEfeito.CA_BASE) {
                    ca = Math.max(ca, efeito.valor() + destreza);
                }
            }
        }
        if (dados.escudo()) {
            ca += 2;
        }
        boolean semNada = dados.armadura() == null && !dados.escudo();
        return ca + dados.efeitos().stream().filter(e -> e.tipo() == TipoDeEfeito.CA)
                .filter(e -> e.alvo() == null || semNada).mapToInt(Efeito::valor).sum();
    }

    /**
     * Regra: PV máximo = PV base + (modificador de CON + extra da raça) × nível.
     * Mesmo com CON muito baixa, ganha pelo menos 1 PV por nível.
     */
    int pvMaximo(DadosDaFicha dados) {
        int porNivel = dados.atributosComEfeitos().modificador(Atributo.CONSTITUICAO) + dados.raca().pvExtraPorNivel()
                + dados.soma(TipoDeEfeito.PV_POR_NIVEL, null);
        return Math.max(dados.nivel(), dados.pvBase() + porNivel * dados.nivel() + dados.soma(TipoDeEfeito.PV, null));
    }

    /** Regra: armadura pesada sem a FOR mínima tira 10 de deslocamento (o Anão não sofre isso). */
    int deslocamento(DadosDaFicha dados) {
        int deslocamento = dados.raca().deslocamento() + dados.soma(TipoDeEfeito.DESLOCAMENTO, null);
        Armadura armadura = dados.armadura();
        boolean faltaForca = armadura != null
                && armadura.forcaMinima() > dados.atributosComEfeitos().valor(Atributo.FORCA);
        if (faltaForca && !dados.raca().semPenalidadeDeArmaduraPesada()) {
            deslocamento -= 10;
        }
        return Math.max(0, deslocamento);
    }

    /** Regra: quem já tem a Defesa sem Armadura de uma classe não ganha a da outra. */
    private boolean defesaSemArmadura(DadosDaFicha dados, String codigo) {
        return dados.classes().stream().filter(c -> c.ehDe("barbaro") || c.ehDe("monge")).findFirst()
                .filter(c -> c.ehDe(codigo)).isPresent();
    }
}
