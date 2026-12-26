package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.SrdDeTeste;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.flyrpg.dados.FonteFixa;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;

class DescansoTest {

    /** Thorin nível 4 (guerreiro, d10), PV máximo 34, CON +3. Machucado: 10 PV. */
    private static final int PV_MAXIMO = 34;
    private static final int CON = 3;

    private Descanso.Estado machucado() {
        return new Descanso.Estado(new PontosDeVida(10, 0, 0, 0, false),
                DadosDeVida.cheios(Classes.GUERREIRO, 4), Condicoes.NENHUMA, null);
    }

    @Nested
    class Curto {

        @Test
        void cadaDadoCuraODadoMaisCon() {
            Descanso descanso = new Descanso(new FonteFixa(6, 2));

            Descanso.ResultadoDoCurto resultado = descanso.curto(machucado(), PV_MAXIMO, CON, 2);

            assertEquals(List.of(9, 5), resultado.rolagens());
            assertEquals(14, resultado.pvRecuperados());
            assertEquals(24, resultado.estado().pv().atual());
            assertEquals(2, resultado.estado().dadosDeVida().disponiveis());
        }

        @Test
        void conNegativaNuncaTiraPv() {
            Descanso descanso = new Descanso(new FonteFixa(1));

            Descanso.ResultadoDoCurto resultado = descanso.curto(machucado(), PV_MAXIMO, -2, 1);

            assertEquals(List.of(0), resultado.rolagens());
            assertEquals(10, resultado.estado().pv().atual());
        }

        @Test
        void curaNaoPassaDoMaximo() {
            Descanso descanso = new Descanso(new FonteFixa(10, 10, 10, 10));

            Descanso.ResultadoDoCurto resultado = descanso.curto(machucado(), PV_MAXIMO, CON, 4);

            assertEquals(PV_MAXIMO, resultado.estado().pv().atual());
            assertEquals(24, resultado.pvRecuperados());
        }

        @Test
        void naoGastaMaisDadosDoQueTem() {
            Descanso descanso = new Descanso(new FonteFixa());

            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> descanso.curto(machucado(), PV_MAXIMO, CON, 5));

            assertEquals(List.of("Só tem 4 dados de vida, pediu 5"), erro.erros());
        }

        @Test
        void podeDescansarSemGastarDado() {
            Descanso.ResultadoDoCurto resultado = new Descanso(new FonteFixa()).curto(machucado(), PV_MAXIMO, CON, 0);

            assertEquals(0, resultado.pvRecuperados());
        }

        @Test
        void bruxoRecuperaOsEspacosDePacto() {
            MagiasDoPersonagem bruxo = new Conjurador(SrdDeTeste::magia)
                    .escolher(Conjuracoes.BRUXO, 4, new Atributos(10, 10, 10, 10, 10, 16), Set.of(), Set.of());
            bruxo = bruxo.comEspacos(bruxo.espacos().gastar(2).gastar(2));
            Descanso.Estado estado = new Descanso.Estado(machucado().pv(), machucado().dadosDeVida(), null, bruxo);

            Descanso.ResultadoDoCurto resultado = new Descanso(new FonteFixa()).curto(estado, PV_MAXIMO, CON, 0);

            assertEquals(2, resultado.estado().magias().espacos().disponiveisNo(2));
        }
    }

    @Nested
    class Longo {

        @Test
        void voltaTodoOPvEAcabaComOsTemporarios() {
            Descanso.Estado estado = new Descanso.Estado(new PontosDeVida(10, 5, 0, 0, false),
                    DadosDeVida.cheios(Classes.GUERREIRO, 4), Condicoes.NENHUMA, null);

            Descanso.Estado depois = new Descanso(new FonteFixa()).longo(estado, PV_MAXIMO);

            assertEquals(PV_MAXIMO, depois.pv().atual());
            assertEquals(0, depois.pv().temporarios());
            assertNull(depois.magias());
        }

        @Test
        void recuperaMetadeDosDadosDeVida() {
            DadosDeVida gastos = new DadosDeVida(10, 4, 4);
            Descanso.Estado estado = new Descanso.Estado(machucado().pv(), gastos, Condicoes.NENHUMA, null);

            Descanso.Estado depois = new Descanso(new FonteFixa()).longo(estado, PV_MAXIMO);

            assertEquals(2, depois.dadosDeVida().disponiveis());
        }

        @Test
        void nivel1RecuperaPeloMenosUmDado() {
            assertEquals(0, new DadosDeVida(10, 1, 1).recuperarNoDescansoLongo().gastos());
        }

        @Test
        void exaustaoCaiUmNivelEOPvMaximoVolta() {
            Descanso.Estado estado = new Descanso.Estado(new PontosDeVida(17, 0, 0, 0, false),
                    DadosDeVida.cheios(Classes.GUERREIRO, 4), Condicoes.NENHUMA.comExaustao(4), null);

            Descanso.Estado depois = new Descanso(new FonteFixa()).longo(estado, PV_MAXIMO);

            assertEquals(3, depois.condicoes().exaustao());
            assertEquals(PV_MAXIMO, depois.pv().atual());   // na exaustão 3 o máximo já não é cortado
        }

        @Test
        void magoRecuperaTodosOsEspacos() {
            MagiasDoPersonagem mago = new Conjurador(SrdDeTeste::magia)
                    .escolher(Conjuracoes.MAGO, 3, new Atributos(10, 10, 10, 16, 10, 10), Set.of(), Set.of());
            mago = mago.comEspacos(mago.espacos().gastar(1).gastar(2));
            Descanso.Estado estado = new Descanso.Estado(machucado().pv(), machucado().dadosDeVida(), null, mago);

            Descanso.Estado depois = new Descanso(new FonteFixa()).longo(estado, PV_MAXIMO);

            assertEquals(4, depois.magias().espacos().disponiveisNo(1));
            assertEquals(2, depois.magias().espacos().disponiveisNo(2));
        }

        @Test
        void caidoA0PvNaoAproveita() {
            Descanso.Estado estado = new Descanso.Estado(new PontosDeVida(0, 0, 3, 0, false),
                    DadosDeVida.cheios(Classes.GUERREIRO, 4), Condicoes.NENHUMA, null);

            assertThrows(RegraVioladaException.class, () -> new Descanso(new FonteFixa()).longo(estado, PV_MAXIMO));
        }
    }
}
