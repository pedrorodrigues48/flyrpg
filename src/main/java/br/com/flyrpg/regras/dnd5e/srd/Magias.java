package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.ABJURACAO;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.ADIVINHACAO;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.CONJURACAO;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.ENCANTAMENTO;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.EVOCACAO;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.ILUSAO;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.NECROMANCIA;
import static br.com.flyrpg.regras.dnd5e.EscolaDeMagia.TRANSMUTACAO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.com.flyrpg.regras.dnd5e.EscolaDeMagia;
import br.com.flyrpg.regras.dnd5e.Magia;

/**
 * Uma seleção das magias mais usadas do SRD 5.1, do truque ao 3º círculo (nomes traduzidos do SRD).
 * O SRD completo entra no compêndio, na Etapa D.
 */
public final class Magias {

    private static final String BARDO = "bardo";
    private static final String BRUXO = "bruxo";
    private static final String CLERIGO = "clerigo";
    private static final String DRUIDA = "druida";
    private static final String FEITICEIRO = "feiticeiro";
    private static final String MAGO = "mago";
    private static final String PALADINO = "paladino";
    private static final String PATRULHEIRO = "patrulheiro";

    /** Sem concentração nem ritual. */
    private static final int NORMAL = 0;
    private static final int CONCENTRACAO = 1;
    private static final int RITUAL = 2;

    // Truques
    public static final Magia CHAMA_SAGRADA = magia("chama-sagrada", "Chama Sagrada", 0, EVOCACAO, NORMAL, CLERIGO);
    public static final Magia ILUSAO_MENOR = magia("ilusao-menor", "Ilusão Menor", 0, ILUSAO, NORMAL, BARDO, BRUXO, FEITICEIRO, MAGO);
    public static final Magia LUZ = magia("luz", "Luz", 0, EVOCACAO, NORMAL, BARDO, CLERIGO, FEITICEIRO, MAGO);
    public static final Magia MAOS_MAGICAS = magia("maos-magicas", "Mãos Mágicas", 0, CONJURACAO, NORMAL, BARDO, BRUXO, FEITICEIRO, MAGO);
    public static final Magia MENSAGEM = magia("mensagem", "Mensagem", 0, TRANSMUTACAO, NORMAL, BARDO, FEITICEIRO, MAGO);
    public static final Magia ORIENTACAO = magia("orientacao", "Orientação", 0, ADIVINHACAO, CONCENTRACAO, CLERIGO, DRUIDA);
    public static final Magia POUPAR_OS_MORIBUNDOS = magia("poupar-os-moribundos", "Poupar os Moribundos", 0, NECROMANCIA, NORMAL, CLERIGO);
    public static final Magia PRESTIDIGITACAO = magia("prestidigitacao", "Prestidigitação", 0, TRANSMUTACAO, NORMAL, BARDO, BRUXO, FEITICEIRO, MAGO);
    public static final Magia RAIO_DE_FOGO = magia("raio-de-fogo", "Raio de Fogo", 0, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia RAIO_DE_GELO = magia("raio-de-gelo", "Raio de Gelo", 0, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia RAJADA_MISTICA = magia("rajada-mistica", "Rajada Mística", 0, EVOCACAO, NORMAL, BRUXO);
    public static final Magia RESISTENCIA = magia("resistencia", "Resistência", 0, ABJURACAO, CONCENTRACAO, CLERIGO, DRUIDA);
    public static final Magia SHILLELAGH = magia("shillelagh", "Shillelagh", 0, TRANSMUTACAO, NORMAL, DRUIDA);
    public static final Magia TAUMATURGIA = magia("taumaturgia", "Taumaturgia", 0, TRANSMUTACAO, NORMAL, CLERIGO);
    public static final Magia ZOMBARIA_VICIOSA = magia("zombaria-viciosa", "Zombaria Viciosa", 0, ENCANTAMENTO, NORMAL, BARDO);

    // 1º círculo
    public static final Magia ARMADURA_ARCANA = magia("armadura-arcana", "Armadura Arcana", 1, ABJURACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia BENCAO = magia("bencao", "Bênção", 1, ENCANTAMENTO, CONCENTRACAO, CLERIGO, PALADINO);
    public static final Magia COMPREENDER_IDIOMAS = magia("compreender-idiomas", "Compreender Idiomas", 1, ADIVINHACAO, RITUAL, BARDO, BRUXO, FEITICEIRO, MAGO);
    public static final Magia CURAR_FERIMENTOS = magia("curar-ferimentos", "Curar Ferimentos", 1, EVOCACAO, NORMAL, BARDO, CLERIGO, DRUIDA, PALADINO, PATRULHEIRO);
    public static final Magia DETECTAR_MAGIA = magia("detectar-magia", "Detectar Magia", 1, ADIVINHACAO, CONCENTRACAO | RITUAL, BARDO, CLERIGO, DRUIDA, PALADINO, PATRULHEIRO, FEITICEIRO, MAGO);
    public static final Magia ENFEITICAR_PESSOA = magia("enfeiticar-pessoa", "Enfeitiçar Pessoa", 1, ENCANTAMENTO, NORMAL, BARDO, BRUXO, DRUIDA, FEITICEIRO, MAGO);
    public static final Magia ESCUDO_ARCANO = magia("escudo-arcano", "Escudo Arcano", 1, ABJURACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia ESCUDO_DA_FE = magia("escudo-da-fe", "Escudo da Fé", 1, ABJURACAO, CONCENTRACAO, CLERIGO, PALADINO);
    public static final Magia FOGO_DAS_FADAS = magia("fogo-das-fadas", "Fogo das Fadas", 1, EVOCACAO, CONCENTRACAO, BARDO, DRUIDA);
    public static final Magia IDENTIFICAR = magia("identificar", "Identificar", 1, ADIVINHACAO, RITUAL, BARDO, MAGO);
    public static final Magia MAOS_FLAMEJANTES = magia("maos-flamejantes", "Mãos Flamejantes", 1, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia MISSEIS_MAGICOS = magia("misseis-magicos", "Mísseis Mágicos", 1, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia ONDA_TROVEJANTE = magia("onda-trovejante", "Onda Trovejante", 1, EVOCACAO, NORMAL, BARDO, DRUIDA, FEITICEIRO, MAGO);
    public static final Magia PALAVRA_CURATIVA = magia("palavra-curativa", "Palavra Curativa", 1, EVOCACAO, NORMAL, BARDO, CLERIGO, DRUIDA);
    public static final Magia PROTECAO_CONTRA_O_BEM_E_O_MAL = magia("protecao-contra-o-bem-e-o-mal", "Proteção contra o Bem e o Mal", 1, ABJURACAO, CONCENTRACAO, BRUXO, CLERIGO, PALADINO, MAGO);
    public static final Magia RECUO_ACELERADO = magia("recuo-acelerado", "Recuo Acelerado", 1, TRANSMUTACAO, CONCENTRACAO, BRUXO, FEITICEIRO, MAGO);
    public static final Magia SONO = magia("sono", "Sono", 1, ENCANTAMENTO, NORMAL, BARDO, FEITICEIRO, MAGO);

    // 2º círculo
    public static final Magia ARMA_ESPIRITUAL = magia("arma-espiritual", "Arma Espiritual", 2, EVOCACAO, NORMAL, CLERIGO);
    public static final Magia IMOBILIZAR_PESSOA = magia("imobilizar-pessoa", "Imobilizar Pessoa", 2, ENCANTAMENTO, CONCENTRACAO, BARDO, BRUXO, CLERIGO, DRUIDA, FEITICEIRO, MAGO);
    public static final Magia INVISIBILIDADE = magia("invisibilidade", "Invisibilidade", 2, ILUSAO, CONCENTRACAO, BARDO, BRUXO, FEITICEIRO, MAGO);
    public static final Magia PASSO_NEBULOSO = magia("passo-nebuloso", "Passo Nebuloso", 2, CONJURACAO, NORMAL, BRUXO, FEITICEIRO, MAGO);
    public static final Magia RAIO_ARDENTE = magia("raio-ardente", "Raio Ardente", 2, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia RESTAURACAO_MENOR = magia("restauracao-menor", "Restauração Menor", 2, ABJURACAO, NORMAL, BARDO, CLERIGO, DRUIDA, PALADINO, PATRULHEIRO);

    // 3º círculo
    public static final Magia BOLA_DE_FOGO = magia("bola-de-fogo", "Bola de Fogo", 3, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia CONTRAMAGICA = magia("contramagica", "Contramágica", 3, ABJURACAO, NORMAL, BRUXO, FEITICEIRO, MAGO);
    public static final Magia DISSIPAR_MAGIA = magia("dissipar-magia", "Dissipar Magia", 3, ABJURACAO, NORMAL, BARDO, BRUXO, CLERIGO, DRUIDA, PALADINO, FEITICEIRO, MAGO);
    public static final Magia ESPIRITOS_GUARDIOES = magia("espiritos-guardioes", "Espíritos Guardiões", 3, CONJURACAO, CONCENTRACAO, CLERIGO);
    public static final Magia RELAMPAGO = magia("relampago", "Relâmpago", 3, EVOCACAO, NORMAL, FEITICEIRO, MAGO);
    public static final Magia REVIVIFICAR = magia("revivificar", "Revivificar", 3, NECROMANCIA, NORMAL, CLERIGO, PALADINO);
    public static final Magia VELOCIDADE = magia("velocidade", "Velocidade", 3, TRANSMUTACAO, CONCENTRACAO, FEITICEIRO, MAGO);
    public static final Magia VOO = magia("voo", "Voo", 3, TRANSMUTACAO, CONCENTRACAO, BRUXO, FEITICEIRO, MAGO);

    private static final List<Magia> TODAS = List.of(
            CHAMA_SAGRADA, ILUSAO_MENOR, LUZ, MAOS_MAGICAS, MENSAGEM, ORIENTACAO, POUPAR_OS_MORIBUNDOS,
            PRESTIDIGITACAO, RAIO_DE_FOGO, RAIO_DE_GELO, RAJADA_MISTICA, RESISTENCIA, SHILLELAGH, TAUMATURGIA,
            ZOMBARIA_VICIOSA,
            ARMADURA_ARCANA, BENCAO, COMPREENDER_IDIOMAS, CURAR_FERIMENTOS, DETECTAR_MAGIA, ENFEITICAR_PESSOA,
            ESCUDO_ARCANO, ESCUDO_DA_FE, FOGO_DAS_FADAS, IDENTIFICAR, MAOS_FLAMEJANTES, MISSEIS_MAGICOS,
            ONDA_TROVEJANTE, PALAVRA_CURATIVA, PROTECAO_CONTRA_O_BEM_E_O_MAL, RECUO_ACELERADO, SONO,
            ARMA_ESPIRITUAL, IMOBILIZAR_PESSOA, INVISIBILIDADE, PASSO_NEBULOSO, RAIO_ARDENTE, RESTAURACAO_MENOR,
            BOLA_DE_FOGO, CONTRAMAGICA, DISSIPAR_MAGIA, ESPIRITOS_GUARDIOES, RELAMPAGO, REVIVIFICAR,
            VELOCIDADE, VOO);

    private Magias() {
    }

    public static List<Magia> todas() {
        return TODAS;
    }

    public static Optional<Magia> porCodigo(String codigo) {
        return TODAS.stream().filter(m -> m.codigo().equals(codigo)).findFirst();
    }

    /** A lista de magias de uma classe, do truque ao círculo pedido. */
    public static List<Magia> daClasse(String codigoDaClasse, int circuloMaximo) {
        return TODAS.stream()
                .filter(m -> m.daClasse(codigoDaClasse) && m.circulo() <= circuloMaximo)
                .toList();
    }

    private static Magia magia(String codigo, String nome, int circulo, EscolaDeMagia escola,
                               int marcas, String... classes) {
        return new Magia(codigo, nome, circulo, escola,
                (marcas & CONCENTRACAO) != 0, (marcas & RITUAL) != 0, Set.of(classes));
    }
}
