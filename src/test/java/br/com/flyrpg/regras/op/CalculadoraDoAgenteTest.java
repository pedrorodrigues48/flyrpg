package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.regras.op.FichaDoAgente.AtaqueDoAgente;
import br.com.flyrpg.regras.op.Recursos.Maximos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculadoraDoAgenteTest {

    /** Vigor 2 e Presença 1. */
    @ParameterizedTest
    @CsvSource({"COMBATENTE,5,22,3,12", "COMBATENTE,10,28,6,15", "COMBATENTE,99,136,60,69",
            "ESPECIALISTA,5,18,4,16", "ESPECIALISTA,10,23,8,20", "ESPECIALISTA,99,113,80,92",
            "OCULTISTA,5,14,5,20", "OCULTISTA,10,18,10,25", "OCULTISTA,99,90,100,115"})
    void vidaEsforcoESanidadeDeCadaClasse(Classe classe, int nex, int pv, int pe, int sanidade) {
        assertThat(UmAgente.de(classe).nex(nex).ficha().maximos()).isEqualTo(new Maximos(pv, pe, sanidade));
    }

    @Test
    void transcenderNaoSobeASanidadeDaqueleNex() {
        assertThat(UmAgente.de(Classe.COMBATENTE).nex(15).ficha().maximos().sanidade()).isEqualTo(18);
        assertThat(UmAgente.de(Classe.COMBATENTE).nex(15).poder(Poder.TRANSCENDER).ficha().maximos().sanidade()).isEqualTo(15);
    }

    @Test
    void origemComEfeitoMudaOsMaximos() {
        assertThat(UmAgente.de(Classe.COMBATENTE).nex(15).origem("desgarrado").ficha().maximos().pv()).isEqualTo(34 + 3);
        assertThat(UmAgente.de(Classe.COMBATENTE).nex(15).origem("vitima").ficha().maximos().sanidade()).isEqualTo(18 + 3);
        assertThat(UmAgente.de(Classe.COMBATENTE).origem("cultista-arrependido").ficha().maximos().sanidade()).isEqualTo(6);
        // +1 PE no 5% e no 15%; o limite por turno sobe, a DT não
        FichaDoAgente universitario = UmAgente.de(Classe.COMBATENTE).nex(15).origem("universitario").ficha();
        assertThat(universitario.maximos().pe()).isEqualTo(9 + 2);
        assertThat(universitario.limiteDePe()).isEqualTo(4);
        assertThat(universitario.dtDosRituais()).isEqualTo(10 + 3 + 1);
    }

    @Test
    void defesaE10MaisAgilidadeMaisProtecao() {
        assertThat(UmAgente.de(Classe.COMBATENTE).ficha().defesa()).isEqualTo(12);
        assertThat(UmAgente.de(Classe.COMBATENTE).usando("protecao-leve").ficha().defesa()).isEqualTo(17);
        assertThat(UmAgente.de(Classe.COMBATENTE).usando("protecao-pesada").usando("escudo").ficha().defesa()).isEqualTo(24);
        assertThat(UmAgente.de(Classe.COMBATENTE).levando("protecao-leve", 1).ficha().defesa()).isEqualTo(12);
    }

    @Test
    void duasProtecoesNaoSomam() {
        assertThat(UmAgente.de(Classe.COMBATENTE).usando("protecao-leve").usando("protecao-pesada").ficha().defesa()).isEqualTo(22);
    }

    @Test
    void tanqueDeGuerraSoContaComProtecaoPesada() {
        assertThat(UmAgente.de(Classe.COMBATENTE).poder("tanque-de-guerra").ficha().defesa()).isEqualTo(12);
        assertThat(UmAgente.de(Classe.COMBATENTE).poder("tanque-de-guerra").usando("protecao-pesada").ficha().defesa()).isEqualTo(24);
    }

    @Test
    void esquivaPedeReflexosEBloqueioPedeFortitude() {
        FichaDoAgente sem = UmAgente.de(Classe.COMBATENTE).ficha();
        assertThat(sem.esquiva()).isNull();
        assertThat(sem.bloqueio()).isNull();
        FichaDoAgente com = UmAgente.de(Classe.COMBATENTE).nex(35).treino(Treino.TREINADO, Pericia.REFLEXOS)
                .treino(Treino.VETERANO, Pericia.FORTITUDE).ficha();
        assertThat(com.esquiva()).isEqualTo(17);
        assertThat(com.bloqueio()).isEqualTo(10);
    }

    @Test
    void periciaSomaOTreinoERolaOAtributo() {
        FichaDoAgente ficha = UmAgente.de(Classe.COMBATENTE).treino(Treino.TREINADO, Pericia.LUTA).ficha();
        assertThat(ficha.pericia(Pericia.LUTA).teste().expressao()).isEqualTo("3d20+5");
        assertThat(ficha.pericia(Pericia.ATLETISMO).teste().expressao()).isEqualTo("3d20");
    }

    @Test
    void algumasPericiasSoComTreino() {
        FichaDoAgente ficha = UmAgente.de(Classe.COMBATENTE).treino(Treino.TREINADO, Pericia.CRIME).ficha();
        assertThat(ficha.pericia(Pericia.CRIME).podeUsar()).isTrue();
        assertThat(ficha.pericia(Pericia.OCULTISMO).podeUsar()).isFalse();
        assertThat(ficha.pericia(Pericia.PERCEPCAO).podeUsar()).isTrue();
    }

    @Test
    void vestimentaSoma2NaPericiaEscolhida() {
        FichaDoAgente ficha = UmAgente.de(Classe.COMBATENTE).usando("vestimenta", Pericia.INTIMIDACAO).ficha();
        assertThat(ficha.pericia(Pericia.INTIMIDACAO).teste().bonus()).isEqualTo(2);
        assertThat(ficha.pericia(Pericia.DIPLOMACIA).teste().bonus()).isZero();
    }

    @Test
    void protecaoPesadaAtrapalhaAsPericiasDeCarga() {
        FichaDoAgente ficha = UmAgente.de(Classe.COMBATENTE).poder("protecao-pesada").usando("protecao-pesada").ficha();
        assertThat(ficha.pericia(Pericia.FURTIVIDADE).teste()).isEqualTo(new Teste(2, false, -5));
        assertThat(ficha.pericia(Pericia.REFLEXOS).teste()).isEqualTo(new Teste(2, false, 0));
    }

    @Test
    void protecaoSemSaberUsarTira2DadosDeForcaEAgilidade() {
        FichaDoAgente ficha = UmAgente.de(Classe.OCULTISTA).usando("protecao-leve").ficha();
        assertThat(ficha.pericia(Pericia.ATLETISMO).teste().dados()).isEqualTo(1);
        assertThat(ficha.pericia(Pericia.REFLEXOS).teste()).isEqualTo(new Teste(2, true, 0));
        assertThat(ficha.pericia(Pericia.VONTADE).teste().dados()).isEqualTo(1);
    }

    @Test
    void oEscudoContaComoProtecaoPesada() {
        assertThat(UmAgente.de(Classe.COMBATENTE).usando("escudo").ficha().pericia(Pericia.LUTA).teste().dados()).isEqualTo(1);
        assertThat(UmAgente.de(Classe.COMBATENTE).poder("protecao-pesada").usando("escudo").ficha()
                .pericia(Pericia.LUTA).teste().dados()).isEqualTo(3);
    }

    @Test
    void cadaPontoDeForcaCarrega5Espacos() {
        assertThat(UmAgente.de(Classe.COMBATENTE).ficha().carga().limite()).isEqualTo(15);
        assertThat(UmAgente.de(Classe.COMBATENTE).atributos(3, 0, 2, 2, 2).ficha().carga().limite()).isEqualTo(2);
        assertThat(UmAgente.de(Classe.COMBATENTE).usando("mochila-militar").ficha().carga().limite()).isEqualTo(17);
        assertThat(UmAgente.de(Classe.ESPECIALISTA).nex(10).trilha("tecnico").ficha().carga().limite()).isEqualTo(20);
    }

    @Test
    void sobrecarregadoPerdeDefesaDeslocamentoEPericias() {
        FichaDoAgente ficha = UmAgente.de(Classe.COMBATENTE).levando("corda", 16).ficha();
        assertThat(ficha.carga().sobrecarregado()).isTrue();
        assertThat(ficha.carga().passouDoMaximo()).isFalse();
        assertThat(ficha.defesa()).isEqualTo(7);
        assertThat(ficha.deslocamento()).isEqualTo(6);
        assertThat(ficha.pericia(Pericia.ACROBACIA).teste().bonus()).isEqualTo(-5);
        assertThat(UmAgente.de(Classe.COMBATENTE).levando("corda", 15).ficha().carga().sobrecarregado()).isFalse();
        assertThat(UmAgente.de(Classe.COMBATENTE).levando("corda", 31).ficha().carga().passouDoMaximo()).isTrue();
    }

    @Test
    void contaOsItensDeCadaCategoria() {
        assertThat(UmAgente.de(Classe.COMBATENTE).usando("protecao-pesada").levando("cicatrizante", 2).levando("corda", 3)
                .ficha().itensPorCategoria()).containsExactly(2, 1, 0, 0);
    }

    @Test
    void aDtDosRituaisE10MaisOLimiteMaisPresenca() {
        assertThat(UmAgente.de(Classe.OCULTISTA).nex(50).atributos(1, 1, 2, 3, 2).ficha().dtDosRituais()).isEqualTo(23);
    }

    @Test
    void ataqueCorpoACorpoUsaLutaESomaForca() {
        AtaqueDoAgente machado = ataque(UmAgente.de(Classe.COMBATENTE).usando("martelo").treino(Treino.TREINADO, Pericia.LUTA), 0);
        assertThat(machado.pericia()).isEqualTo(Pericia.LUTA);
        assertThat(machado.teste().expressao()).isEqualTo("3d20+5");
        assertThat(machado.dano()).isEqualTo("1d6+3");
    }

    @Test
    void noCriticoSoOsDadosDaArmaMultiplicam() {
        AtaqueDoAgente punhal = ataque(UmAgente.de(Classe.COMBATENTE).usando("punhal"), 0);
        assertThat(punhal.margem()).isEqualTo(20);
        assertThat(punhal.multiplicador()).isEqualTo(3);
        assertThat(punhal.danoCritico()).isEqualTo("3d4+3");
    }

    @Test
    void armaAgilUsaAAgilidadeSeForMaior() {
        AtaqueDoAgente faca = ataque(UmAgente.de(Classe.COMBATENTE).atributos(3, 1, 1, 2, 2).usando("faca"), 0);
        assertThat(faca.teste().dados()).isEqualTo(3);
        assertThat(faca.dano()).isEqualTo("1d4+3");
    }

    @Test
    void armaDeArremessoTambemSaiVoandoComPontariaESomaForca() {
        AtaqueDoAgente faca = ataque(UmAgente.de(Classe.COMBATENTE).usando("faca"), 1);
        assertThat(faca.nome()).isEqualTo("Faca, arremessando");
        assertThat(faca.pericia()).isEqualTo(Pericia.PONTARIA);
        assertThat(faca.dano()).isEqualTo("1d4+3");
    }

    @Test
    void armaDeFogoNaoSomaAtributo() {
        AtaqueDoAgente pistola = ataque(UmAgente.de(Classe.COMBATENTE).usando("pistola"), 0);
        assertThat(pistola.pericia()).isEqualTo(Pericia.PONTARIA);
        assertThat(pistola.teste().dados()).isEqualTo(2);
        assertThat(pistola.dano()).isEqualTo("1d12");
    }

    @Test
    void atacarSemSaberUsarTira2Dados() {
        assertThat(ataque(UmAgente.de(Classe.OCULTISTA).usando("espada"), 0).teste()).isEqualTo(new Teste(1, false, 0));
        assertThat(ataque(UmAgente.de(Classe.OCULTISTA).usando("espada"), 0).sabeUsar()).isFalse();
        assertThat(ataque(UmAgente.de(Classe.COMBATENTE).usando("espada"), 0).teste()).isEqualTo(new Teste(3, false, 0));
        assertThat(ataque(UmAgente.de(Classe.ESPECIALISTA).poder("ninja-urbano").usando("espada"), 0).sabeUsar()).isTrue();
        assertThat(ataque(UmAgente.de(Classe.ESPECIALISTA).poder("balistica-avancada").usando("espada"), 0).sabeUsar()).isFalse();
    }

    @Test
    void golpePesadoPoeMaisUmDado() {
        assertThat(ataque(UmAgente.de(Classe.COMBATENTE).poder("golpe-pesado").usando("martelo"), 0).dano()).isEqualTo("2d6+3");
    }

    @Test
    void aMargemDeAmeacaCresceComOsPoderes() {
        AtaqueDoAgente faca = ataque(UmAgente.de(Classe.COMBATENTE).nex(10).trilha("guerreiro").poder("golpe-de-sorte").usando("faca"), 0);
        assertThat(faca.margem()).isEqualTo(16);
    }

    @Test
    void desarmadoCausa1D3EArtistaMarcialMelhora() {
        assertThat(ataque(UmAgente.de(Classe.COMBATENTE), 0).dano()).isEqualTo("1d3+3");
        assertThat(ataque(UmAgente.de(Classe.COMBATENTE).usando("soqueira"), 0).dano()).isEqualTo("1d3+4");
        assertThat(ataque(UmAgente.de(Classe.COMBATENTE).nex(35).poder("artista-marcial"), 0).dano()).isEqualTo("1d8+3");
        assertThat(ataque(UmAgente.de(Classe.COMBATENTE).nex(70).poder("artista-marcial"), 0).dano()).isEqualTo("1d10+3");
    }

    @Test
    void aVersatilidadeDaSoOComecoDaOutraTrilha() {
        assertThat(UmAgente.de(Classe.COMBATENTE).nex(50).trilha("guerreiro").versatil("tropa-de-choque").ficha().maximos().pv())
                .isEqualTo(76 + 10);
    }

    @Test
    void condicoesEntramNaFicha() {
        FichaDoAgente ficha = UmAgente.de(Classe.COMBATENTE).condicao(Condicao.EXAUSTO).ficha();
        assertThat(ficha.defesa()).isEqualTo(10);
        assertThat(ficha.deslocamento()).isEqualTo(4.5);
        assertThat(ficha.pericia(Pericia.LUTA).teste()).isEqualTo(new Teste(1, false, 0));
        assertThat(ficha.pericia(Pericia.VONTADE).teste()).isEqualTo(new Teste(1, false, 0));
    }

    private static AtaqueDoAgente ataque(UmAgente agente, int qual) {
        return agente.ficha().ataques().get(qual);
    }
}
