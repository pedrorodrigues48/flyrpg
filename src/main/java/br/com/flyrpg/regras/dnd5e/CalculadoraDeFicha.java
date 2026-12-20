package br.com.flyrpg.regras.dnd5e;

import java.util.EnumMap;
import java.util.Map;

import br.com.flyrpg.regras.dnd5e.Ficha.Bonus;
import br.com.flyrpg.regras.dnd5e.Ficha.ValorDeAtributo;

/** Faz todas as contas da ficha a partir das escolhas do personagem. */
public final class CalculadoraDeFicha {

    public Ficha calcular(DadosDaFicha dados) {
        Atributos atributos = dados.atributos();
        int proficiencia = Proficiencia.bonusPorNivel(dados.nivel());

        Map<Atributo, ValorDeAtributo> valores = new EnumMap<>(Atributo.class);
        Map<Atributo, Bonus> salvaguardas = new EnumMap<>(Atributo.class);
        for (Atributo atributo : Atributo.values()) {
            int modificador = atributos.modificador(atributo);
            valores.put(atributo, new ValorDeAtributo(atributos.valor(atributo), modificador));
            // Regra: salvaguarda = modificador + proficiência, se a classe der proficiência nela.
            boolean proficiente = dados.salvaguardas().contains(atributo);
            salvaguardas.put(atributo, new Bonus(modificador + (proficiente ? proficiencia : 0), proficiente, false));
        }

        Map<Pericia, Bonus> pericias = new EnumMap<>(Pericia.class);
        for (Pericia pericia : Pericia.values()) {
            pericias.put(pericia, bonusDePericia(dados, pericia, proficiencia));
        }

        return new Ficha(
                dados.nivel(),
                proficiencia,
                valores,
                salvaguardas,
                pericias,
                10 + pericias.get(Pericia.PERCEPCAO).valor(),
                atributos.modificador(Atributo.DESTREZA),
                classeDeArmadura(dados),
                pvMaximo(dados),
                deslocamento(dados),
                dados.armadura() != null && dados.armadura().desvantagemEmFurtividade());
    }

    /** Regra: perícia = modificador + proficiência; com especialização, a proficiência conta duas vezes. */
    private Bonus bonusDePericia(DadosDaFicha dados, Pericia pericia, int proficiencia) {
        boolean proficiente = dados.pericias().contains(pericia);
        boolean especialista = dados.especialidades().contains(pericia);
        int valor = dados.atributos().modificador(pericia.atributo());
        if (proficiente) {
            valor += proficiencia;
        }
        if (especialista) {
            valor += proficiencia;
        }
        return new Bonus(valor, proficiente, especialista);
    }

    /**
     * Regras da CA:
     * sem armadura = 10 + DES (Bárbaro soma CON; Monge soma SAB se também estiver sem escudo);
     * com armadura, ver {@link Armadura#caCom(int)}; escudo soma +2.
     */
    int classeDeArmadura(DadosDaFicha dados) {
        Atributos atributos = dados.atributos();
        int destreza = atributos.modificador(Atributo.DESTREZA);
        int ca;
        if (dados.armadura() != null) {
            ca = dados.armadura().caCom(destreza);
        } else if (ehDaClasse(dados, "barbaro")) {
            ca = 10 + destreza + atributos.modificador(Atributo.CONSTITUICAO);
        } else if (ehDaClasse(dados, "monge") && !dados.escudo()) {
            ca = 10 + destreza + atributos.modificador(Atributo.SABEDORIA);
        } else {
            ca = 10 + destreza;
        }
        if (dados.escudo()) {
            ca += 2;
        }
        return ca;
    }

    /**
     * Regra: PV máximo = PV base + (modificador de CON + extra da raça) × nível.
     * Mesmo com CON muito baixa, ganha pelo menos 1 PV por nível.
     */
    int pvMaximo(DadosDaFicha dados) {
        int porNivel = dados.atributos().modificador(Atributo.CONSTITUICAO) + dados.raca().pvExtraPorNivel();
        return Math.max(dados.nivel(), dados.pvBase() + porNivel * dados.nivel());
    }

    /** Regra: armadura pesada sem a FOR mínima tira 10 de deslocamento (o Anão não sofre isso). */
    int deslocamento(DadosDaFicha dados) {
        int deslocamento = dados.raca().deslocamento();
        Armadura armadura = dados.armadura();
        boolean faltaForca = armadura != null
                && armadura.forcaMinima() > dados.atributos().valor(Atributo.FORCA);
        if (faltaForca && !dados.raca().semPenalidadeDeArmaduraPesada()) {
            deslocamento -= 10;
        }
        return deslocamento;
    }

    private boolean ehDaClasse(DadosDaFicha dados, String codigo) {
        return dados.classe().codigo().equals(codigo);
    }
}
