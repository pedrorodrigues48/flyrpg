package br.com.flyrpg.regras.dnd5e;

import java.util.Optional;
import java.util.Set;

/**
 * As magias do personagem agora. Imutável.
 *
 * @param truques         códigos dos truques que sabe
 * @param magias          códigos das magias preparadas (quem prepara) ou conhecidas (quem conhece)
 * @param espacos         os espaços de magia, com os gastos
 * @param pacto           os espaços do Bruxo, quando ele também tem os de outra classe; senão, nenhum
 * @param concentrandoEm  código da magia em que está concentrado, ou null
 */
public record MagiasDoPersonagem(Set<String> truques, Set<String> magias, Espacos espacos, Espacos pacto,
                                String concentrandoEm) {

    public MagiasDoPersonagem {
        truques = Set.copyOf(truques);
        magias = Set.copyOf(magias);
    }

    public MagiasDoPersonagem(Set<String> truques, Set<String> magias, Espacos espacos, String concentrandoEm) {
        this(truques, magias, espacos, Espacos.NENHUM, concentrandoEm);
    }

    public Optional<String> concentracao() {
        return Optional.ofNullable(concentrandoEm);
    }

    public MagiasDoPersonagem comEspacos(Espacos novosEspacos) {
        return new MagiasDoPersonagem(truques, magias, novosEspacos, pacto, concentrandoEm);
    }

    public MagiasDoPersonagem comPacto(Espacos novoPacto) {
        return new MagiasDoPersonagem(truques, magias, espacos, novoPacto, concentrandoEm);
    }

    /** O maior círculo de espaço que ele tem, contando os de pacto. */
    public int circuloMaisAlto() {
        return Math.max(espacos.circuloMaisAlto(), pacto.circuloMaisAlto());
    }

    public MagiasDoPersonagem comConcentracaoEm(String codigoDaMagia) {
        return new MagiasDoPersonagem(truques, magias, espacos, pacto, codigoDaMagia);
    }

    public MagiasDoPersonagem semConcentracao() {
        return comConcentracaoEm(null);
    }

    /** Descanso longo: todos os espaços voltam. */
    public MagiasDoPersonagem aposDescansoLongo() {
        return comEspacos(espacos.recuperarTodos()).comPacto(pacto.recuperarTodos());
    }

    /** Descanso curto: só os espaços de pacto (Bruxo) voltam. */
    public MagiasDoPersonagem aposDescansoCurto() {
        return (espacos.dePacto() ? comEspacos(espacos.recuperarTodos()) : this).comPacto(pacto.recuperarTodos());
    }
}
