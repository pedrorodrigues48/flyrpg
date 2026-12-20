package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.Atributo.CARISMA;
import static br.com.flyrpg.regras.dnd5e.Atributo.CONSTITUICAO;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static br.com.flyrpg.regras.dnd5e.Atributo.INTELIGENCIA;
import static br.com.flyrpg.regras.dnd5e.Atributo.SABEDORIA;
import static br.com.flyrpg.regras.dnd5e.Pericia.ACROBACIA;
import static br.com.flyrpg.regras.dnd5e.Pericia.ARCANISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.ATLETISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.ATUACAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.ENGANACAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.FURTIVIDADE;
import static br.com.flyrpg.regras.dnd5e.Pericia.HISTORIA;
import static br.com.flyrpg.regras.dnd5e.Pericia.INTIMIDACAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.INTUICAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.INVESTIGACAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.LIDAR_COM_ANIMAIS;
import static br.com.flyrpg.regras.dnd5e.Pericia.MEDICINA;
import static br.com.flyrpg.regras.dnd5e.Pericia.NATUREZA;
import static br.com.flyrpg.regras.dnd5e.Pericia.PERCEPCAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.PERSUASAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.PRESTIDIGITACAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.RELIGIAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.SOBREVIVENCIA;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Pericia;

/** As 12 classes do SRD 5.1 (CC-BY 4.0). */
public final class Classes {

    public static final Classe BARBARO = new Classe("barbaro", "Bárbaro", 12,
            Set.of(FORCA, CONSTITUICAO), 2,
            Set.of(LIDAR_COM_ANIMAIS, ATLETISMO, INTIMIDACAO, NATUREZA, PERCEPCAO, SOBREVIVENCIA));

    public static final Classe BARDO = new Classe("bardo", "Bardo", 8,
            Set.of(DESTREZA, CARISMA), 3,
            EnumSet.allOf(Pericia.class));

    public static final Classe CLERIGO = new Classe("clerigo", "Clérigo", 8,
            Set.of(SABEDORIA, CARISMA), 2,
            Set.of(HISTORIA, INTUICAO, MEDICINA, PERSUASAO, RELIGIAO));

    public static final Classe DRUIDA = new Classe("druida", "Druida", 8,
            Set.of(INTELIGENCIA, SABEDORIA), 2,
            Set.of(ARCANISMO, LIDAR_COM_ANIMAIS, INTUICAO, MEDICINA, NATUREZA, PERCEPCAO, RELIGIAO, SOBREVIVENCIA));

    public static final Classe GUERREIRO = new Classe("guerreiro", "Guerreiro", 10,
            Set.of(FORCA, CONSTITUICAO), 2,
            Set.of(ACROBACIA, LIDAR_COM_ANIMAIS, ATLETISMO, HISTORIA, INTUICAO, INTIMIDACAO, PERCEPCAO, SOBREVIVENCIA));

    public static final Classe MONGE = new Classe("monge", "Monge", 8,
            Set.of(FORCA, DESTREZA), 2,
            Set.of(ACROBACIA, ATLETISMO, HISTORIA, INTUICAO, RELIGIAO, FURTIVIDADE));

    public static final Classe PALADINO = new Classe("paladino", "Paladino", 10,
            Set.of(SABEDORIA, CARISMA), 2,
            Set.of(ATLETISMO, INTUICAO, INTIMIDACAO, MEDICINA, PERSUASAO, RELIGIAO));

    public static final Classe PATRULHEIRO = new Classe("patrulheiro", "Patrulheiro", 10,
            Set.of(FORCA, DESTREZA), 3,
            Set.of(LIDAR_COM_ANIMAIS, ATLETISMO, INTUICAO, INVESTIGACAO, NATUREZA, PERCEPCAO, FURTIVIDADE, SOBREVIVENCIA));

    public static final Classe LADINO = new Classe("ladino", "Ladino", 8,
            Set.of(DESTREZA, INTELIGENCIA), 4,
            Set.of(ACROBACIA, ATLETISMO, ENGANACAO, INTUICAO, INTIMIDACAO, INVESTIGACAO, PERCEPCAO,
                    ATUACAO, PERSUASAO, PRESTIDIGITACAO, FURTIVIDADE));

    public static final Classe FEITICEIRO = new Classe("feiticeiro", "Feiticeiro", 6,
            Set.of(CONSTITUICAO, CARISMA), 2,
            Set.of(ARCANISMO, ENGANACAO, INTUICAO, INTIMIDACAO, PERSUASAO, RELIGIAO));

    public static final Classe BRUXO = new Classe("bruxo", "Bruxo", 8,
            Set.of(SABEDORIA, CARISMA), 2,
            Set.of(ARCANISMO, ENGANACAO, HISTORIA, INTIMIDACAO, INVESTIGACAO, NATUREZA, RELIGIAO));

    public static final Classe MAGO = new Classe("mago", "Mago", 6,
            Set.of(INTELIGENCIA, SABEDORIA), 2,
            Set.of(ARCANISMO, HISTORIA, INTUICAO, INVESTIGACAO, MEDICINA, RELIGIAO));

    private static final List<Classe> TODAS = List.of(
            BARBARO, BARDO, CLERIGO, DRUIDA, GUERREIRO, MONGE,
            PALADINO, PATRULHEIRO, LADINO, FEITICEIRO, BRUXO, MAGO);

    private Classes() {
    }

    public static List<Classe> todas() {
        return TODAS;
    }

    public static Optional<Classe> porCodigo(String codigo) {
        return TODAS.stream().filter(c -> c.codigo().equals(codigo)).findFirst();
    }
}
