package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.SrdDeTeste;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;

class ConjuradorTest {

    private final Conjurador conjurador = new Conjurador(SrdDeTeste::magia);

    /** Elara, maga. INT 16 (+3): no nível 1 sabe 3 truques e prepara 4 magias. */
    private final Atributos elara = new Atributos(8, 14, 13, 16, 12, 10);

    private MagiasDoPersonagem elaraNoNivel(int nivel, Set<String> magias) {
        return conjurador.escolher(Conjuracoes.MAGO, nivel, elara,
                Set.of("raio-de-fogo", "luz", "maos-magicas"), magias);
    }

    private MagiasDoPersonagem elaraNivel1() {
        return elaraNoNivel(1, Set.of("misseis-magicos", "escudo-arcano", "sono", "detectar-magia"));
    }

    @Nested
    class Escolher {

        @Test
        void escolhaCertaVemComOsEspacosCheios() {
            MagiasDoPersonagem magias = elaraNivel1();

            assertEquals(2, magias.espacos().disponiveisNo(1));
            assertTrue(magias.concentracao().isEmpty());
        }

        @Test
        void podeEscolherMenosQueOLimite() {
            MagiasDoPersonagem magias = elaraNoNivel(1, Set.of("misseis-magicos"));

            assertEquals(Set.of("misseis-magicos"), magias.magias());
        }

        @Test
        void naoPreparaMaisQueOLimite() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class, () -> elaraNoNivel(1,
                    Set.of("misseis-magicos", "escudo-arcano", "sono", "detectar-magia", "armadura-arcana")));

            assertEquals(List.of("Escolheu 5 magias; dá pra preparar no máximo 4"), erro.erros());
        }

        @Test
        void naoEscolheMagiaDeOutraClasse() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> elaraNoNivel(1, Set.of("curar-ferimentos")));

            assertEquals(List.of("Curar Ferimentos não está na lista de magias da classe"), erro.erros());
        }

        @Test
        void naoEscolheCirculoQueAindaNaoAlcanca() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> elaraNoNivel(1, Set.of("bola-de-fogo")));

            assertEquals(List.of("Bola de Fogo é de 3º círculo; no nível 1 o máximo é 1º"), erro.erros());
        }

        @Test
        void noNivel5JaPodeBolaDeFogo() {
            assertTrue(elaraNoNivel(5, Set.of("bola-de-fogo")).magias().contains("bola-de-fogo"));
        }

        @Test
        void truqueNaListaDeMagiasEMagiaNaDeTruques() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.escolher(Conjuracoes.MAGO, 1, elara, Set.of("misseis-magicos"), Set.of("luz")));

            assertTrue(erro.erros().contains("Mísseis Mágicos não é truque"), erro.erros().toString());
            assertTrue(erro.erros().contains("Luz é truque: vai na lista de truques"), erro.erros().toString());
        }

        @Test
        void truquesDemaisEMagiaQueNaoExiste() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.escolher(Conjuracoes.MAGO, 1, elara,
                            Set.of("raio-de-fogo", "luz", "maos-magicas", "raio-de-gelo"), Set.of("sabre-de-luz")));

            assertTrue(erro.erros().contains("Magia não existe: sabre-de-luz"), erro.erros().toString());
            assertTrue(erro.erros().contains("Escolheu 4 truques; no nível 1 são no máximo 3"), erro.erros().toString());
        }

        @Test
        void bardoConheceEmVezDePreparar() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.escolher(Conjuracoes.BARDO, 1, elara, Set.of(),
                            Set.of("curar-ferimentos", "sono", "palavra-curativa", "identificar", "onda-trovejante")));

            assertEquals(List.of("Escolheu 5 magias; dá pra conhecer no máximo 4"), erro.erros());
        }
    }

    @Nested
    class Conjurar {

        @Test
        void magiaGastaUmEspacoDoCirculo() {
            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.MAGO, elaraNivel1(),
                    "misseis-magicos", 1, false);

            assertTrue(resultado.gastouEspaco());
            assertEquals(1, resultado.magias().espacos().disponiveisNo(1));
        }

        @Test
        void truqueNaoGastaEspaco() {
            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.MAGO, elaraNivel1(),
                    "raio-de-fogo", 0, false);

            assertFalse(resultado.gastouEspaco());
            assertEquals(2, resultado.magias().espacos().disponiveisNo(1));
        }

        @Test
        void podeUsarEspacoDeCirculoMaior() {
            MagiasDoPersonagem nivel3 = elaraNoNivel(3, Set.of("misseis-magicos"));

            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.MAGO, nivel3, "misseis-magicos", 2, false);

            assertEquals(2, resultado.circuloDoEspaco());
            assertEquals(4, resultado.magias().espacos().disponiveisNo(1));
            assertEquals(1, resultado.magias().espacos().disponiveisNo(2));
        }

        @Test
        void naoUsaEspacoMenorQueAMagia() {
            MagiasDoPersonagem nivel5 = elaraNoNivel(5, Set.of("bola-de-fogo"));

            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.conjurar(Conjuracoes.MAGO, nivel5, "bola-de-fogo", 2, false));

            assertEquals(List.of("Bola de Fogo é de 3º círculo: precisa de espaço de 3º ou maior"), erro.erros());
        }

        @Test
        void semEspacoNaoConjura() {
            MagiasDoPersonagem magias = elaraNivel1();
            magias = conjurador.conjurar(Conjuracoes.MAGO, magias, "misseis-magicos", 1, false).magias();
            magias = conjurador.conjurar(Conjuracoes.MAGO, magias, "sono", 1, false).magias();
            MagiasDoPersonagem semEspaco = magias;

            assertThrows(RegraVioladaException.class,
                    () -> conjurador.conjurar(Conjuracoes.MAGO, semEspaco, "escudo-arcano", 1, false));
        }

        @Test
        void soConjuraOQuePreparou() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.conjurar(Conjuracoes.MAGO, elaraNivel1(), "armadura-arcana", 1, false));

            assertEquals(List.of("Armadura Arcana não está entre as magias preparadas"), erro.erros());
        }

        @Test
        void ritualNaoGastaEspaco() {
            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.MAGO, elaraNivel1(),
                    "detectar-magia", 0, true);

            assertFalse(resultado.gastouEspaco());
            assertEquals(2, resultado.magias().espacos().disponiveisNo(1));
        }

        @Test
        void soMagiaDeRitualViraRitual() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.conjurar(Conjuracoes.MAGO, elaraNivel1(), "sono", 0, true));

            assertEquals(List.of("Sono não é ritual"), erro.erros());
        }

        @Test
        void feiticeiroNaoConjuraRitual() {
            MagiasDoPersonagem feiticeira = conjurador.escolher(Conjuracoes.FEITICEIRO, 1, elara,
                    Set.of(), Set.of("detectar-magia"));

            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> conjurador.conjurar(Conjuracoes.FEITICEIRO, feiticeira, "detectar-magia", 0, true));

            assertEquals(List.of("Essa classe não conjura rituais"), erro.erros());
        }

        @Test
        void bruxoGastaEspacoDePactoEEleVoltaNoDescansoCurto() {
            MagiasDoPersonagem bruxo = conjurador.escolher(Conjuracoes.BRUXO, 3, elara,
                    Set.of(), Set.of("enfeiticar-pessoa"));

            MagiasDoPersonagem depois = conjurador.conjurar(Conjuracoes.BRUXO, bruxo, "enfeiticar-pessoa", 2, false).magias();

            assertEquals(1, depois.espacos().disponiveisNo(2));
            assertEquals(2, depois.aposDescansoCurto().espacos().disponiveisNo(2));
        }

        @Test
        void magoSoRecuperaEspacosNoDescansoLongo() {
            MagiasDoPersonagem depois = conjurador.conjurar(Conjuracoes.MAGO, elaraNivel1(),
                    "misseis-magicos", 1, false).magias();

            assertEquals(1, depois.aposDescansoCurto().espacos().disponiveisNo(1));
            assertEquals(2, depois.aposDescansoLongo().espacos().disponiveisNo(1));
        }
    }

    @Nested
    class ManterConcentracao {

        private MagiasDoPersonagem clerigaNivel3() {
            Atributos sabia = new Atributos(10, 10, 14, 10, 16, 10);
            return conjurador.escolher(Conjuracoes.CLERIGO, 3, sabia, Set.of(),
                    Set.of("bencao", "escudo-da-fe", "arma-espiritual", "curar-ferimentos"));
        }

        @Test
        void magiaDeConcentracaoFicaMarcada() {
            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.CLERIGO, clerigaNivel3(), "bencao", 1, false);

            assertEquals(Optional.of("bencao"), resultado.magias().concentracao());
            assertTrue(resultado.encerrou().isEmpty());
        }

        @Test
        void novaConcentracaoDerrubaAAntiga() {
            MagiasDoPersonagem abencoando = conjurador.conjurar(Conjuracoes.CLERIGO, clerigaNivel3(), "bencao", 1, false).magias();

            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.CLERIGO, abencoando, "escudo-da-fe", 1, false);

            assertEquals(Optional.of("escudo-da-fe"), resultado.magias().concentracao());
            assertEquals(Optional.of("bencao"), resultado.encerrou());
        }

        @Test
        void magiaSemConcentracaoNaoAtrapalha() {
            MagiasDoPersonagem abencoando = conjurador.conjurar(Conjuracoes.CLERIGO, clerigaNivel3(), "bencao", 1, false).magias();

            ResultadoDaConjuracao resultado = conjurador.conjurar(Conjuracoes.CLERIGO, abencoando, "arma-espiritual", 2, false);

            assertEquals(Optional.of("bencao"), resultado.magias().concentracao());
            assertTrue(resultado.encerrou().isEmpty());
        }

        @Test
        void cdDoTesteEhDezOuMetadeDoDano() {
            assertEquals(10, Concentracao.cdAoSofrer(5));
            assertEquals(10, Concentracao.cdAoSofrer(21));
            assertEquals(11, Concentracao.cdAoSofrer(22));
            assertEquals(25, Concentracao.cdAoSofrer(50));
        }

        @Test
        void passarNoTesteMantemAConcentracao() {
            MagiasDoPersonagem abencoando = clerigaNivel3().comConcentracaoEm("bencao");

            assertSame(abencoando, Concentracao.aposDano(abencoando, 8, 10));
        }

        @Test
        void falharNoTestePerdeAConcentracao() {
            MagiasDoPersonagem abencoando = clerigaNivel3().comConcentracaoEm("bencao");

            MagiasDoPersonagem depois = Concentracao.aposDano(abencoando, 30, 14);   // CD 15

            assertTrue(depois.concentracao().isEmpty());
        }

        @Test
        void semConcentracaoODanoNaoMudaNada() {
            MagiasDoPersonagem semNada = clerigaNivel3();

            assertSame(semNada, Concentracao.aposDano(semNada, 30, 1));
        }
    }
}
