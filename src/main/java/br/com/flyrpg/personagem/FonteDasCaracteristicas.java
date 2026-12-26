package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.dnd5e.Caracteristica;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import java.util.Optional;

/** Quem sabe o que a classe e a subclasse dão. O módulo de características responde; a ficha só pergunta. */
public interface FonteDasCaracteristicas {

    CaracteristicasDoPersonagem de(PersonagemDnd5e personagem);

    /**
     * De quem está sendo criado, no nível 1, sem nada escolhido nem gasto.
     *
     * @param daRaca,doAntecedente o que os criados por alguém fazem na ficha
     */
    CaracteristicasDoPersonagem deNovo(Classe classe, Optional<Caracteristica> daRaca, Optional<Caracteristica> doAntecedente);

    /** A subclasse que ele escolheu nesta classe. */
    Optional<Subclasse> subclasseDe(PersonagemDnd5e personagem, String classe);
}
