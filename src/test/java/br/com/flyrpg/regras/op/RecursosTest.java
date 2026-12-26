package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.regras.op.Interludio.Acao;
import br.com.flyrpg.regras.op.Interludio.Conforto;
import br.com.flyrpg.regras.op.Recursos.Maximos;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RecursosTest {

    private static final Maximos MAX = new Maximos(20, 5, 12);
    private final Recursos cheio = Recursos.cheios(MAX);

    @Test
    void oDanoGastaOsTemporariosPrimeiro() {
        Recursos depois = cheio.ganharPvTemporarios(5).sofrerDano(8);
        assertThat(depois.pvTemporarios()).isZero();
        assertThat(depois.pv()).isEqualTo(17);
    }

    @Test
    void a0PvFicaMorrendoEOPvNaoFicaNegativo() {
        Recursos caido = cheio.sofrerDano(50);
        assertThat(caido.pv()).isZero();
        assertThat(caido.morte().ativa()).isTrue();
    }

    @Test
    void tresTurnosMorrendoNaMesmaCenaMata() {
        Recursos caido = cheio.sofrerDano(20).comecarTurno().comecarTurno();
        assertThat(caido.morte().perdido()).isFalse();
        assertThat(caido.comecarTurno().morte().perdido()).isTrue();
        assertThat(caido.comecarTurno().curar(10, MAX).pv()).isZero();
    }

    @Test
    void osTurnosContamMesmoSeLevantouNoMeioDaCena() {
        Recursos caiuDeNovo = cheio.sofrerDano(20).comecarTurno().comecarTurno().curar(5, MAX).sofrerDano(5);
        assertThat(caiuDeNovo.comecarTurno().morte().perdido()).isTrue();
        assertThat(caiuDeNovo.acabarACena().comecarTurno().morte().perdido()).isFalse();
    }

    @Test
    void curarTiraDeMorrendoENaoPassaDoMaximo() {
        Recursos depois = cheio.sofrerDano(20).curar(50, MAX);
        assertThat(depois.morte().ativa()).isFalse();
        assertThat(depois.pv()).isEqualTo(20);
    }

    @Test
    void socorrerComeca20ESobe5ACadaVez() {
        Recursos caido = cheio.sofrerDano(20);
        assertThat(caido.morte().dtDoSocorro()).isEqualTo(20);
        Recursos socorrido = caido.estabilizar();
        assertThat(socorrido.morte().ativa()).isFalse();
        assertThat(socorrido.pv()).isZero();
        assertThat(socorrido.morte().dtDoSocorro()).isEqualTo(25);
    }

    @Test
    void a0DeSanidadeFicaEnlouquecendoETresTurnosPerdemAPessoa() {
        Recursos louco = cheio.perderSanidade(12);
        assertThat(louco.loucura().ativa()).isTrue();
        assertThat(louco.acalmar().loucura().ativa()).isFalse();
        assertThat(louco.comecarTurno().comecarTurno().comecarTurno().loucura().perdido()).isTrue();
        assertThat(louco.recuperarSanidade(1, MAX).loucura().ativa()).isFalse();
    }

    @Test
    void acalmarComeca20ESobe5ACadaVezNaMesmaCena() {
        Recursos louco = cheio.perderSanidade(12);
        assertThat(louco.loucura().dtDoSocorro()).isEqualTo(20);
        Recursos deNovo = louco.acalmar().perderSanidade(1);
        assertThat(deNovo.loucura().ativa()).isTrue();
        assertThat(deNovo.loucura().dtDoSocorro()).isEqualTo(25);
        assertThat(deNovo.acabarACena().loucura().dtDoSocorro()).isEqualTo(20);
    }

    @Test
    void naoGastaMaisPeDoQueTem() {
        assertThat(cheio.gastarPe(5).pe()).isZero();
        assertThatThrownBy(() -> cheio.gastarPe(6)).hasMessage("Faltam PE: custa 6 e restam 5");
    }

    @Test
    void machucadoEPerturbadoSaoDaMetadeParaBaixo() {
        assertThat(cheio.sofrerDano(9).machucado(MAX)).isFalse();
        assertThat(cheio.sofrerDano(10).machucado(MAX)).isTrue();
        assertThat(cheio.perderSanidade(5).perturbado(MAX)).isFalse();
        assertThat(cheio.perderSanidade(6).perturbado(MAX)).isTrue();
    }

    @Test
    void quandoOMaximoSobeOQueRestaSobeJunto() {
        Recursos ferido = cheio.sofrerDano(5);
        assertThat(ferido.comNovosMaximos(MAX, new Maximos(26, 8, 15)))
                .isEqualTo(new Recursos(21, 0, 8, 15, Beira.LONGE, Beira.LONGE));
        assertThat(cheio.comNovosMaximos(MAX, new Maximos(18, 5, 12)).pv()).isEqualTo(18);
    }

    @ParameterizedTest
    @CsvSource({"PRECARIO,2", "NORMAL,5", "CONFORTAVEL,10", "LUXUOSO,15"})
    void oConfortoMudaQuantoSeRecupera(Conforto conforto, int quanto) {
        assertThat(Interludio.recupera(5, conforto)).isEqualTo(quanto);
    }

    @Test
    void dormirDaPvEPeERelaxarDaSanidade() {
        Recursos gasto = cheio.sofrerDano(10).gastarPe(5).perderSanidade(10);
        Recursos dormiu = Interludio.descansar(gasto, MAX, 3, Set.of(Acao.DORMIR), Conforto.NORMAL, 0);
        assertThat(dormiu).isEqualTo(new Recursos(13, 0, 3, 2, Beira.LONGE, Beira.LONGE));
        Recursos relaxou = Interludio.descansar(gasto, MAX, 3, Set.of(Acao.RELAXAR), Conforto.NORMAL, 2);
        assertThat(relaxou.sanidade()).isEqualTo(2 + 3 + 2);
        assertThat(relaxou.pv()).isEqualTo(10);
    }
}
