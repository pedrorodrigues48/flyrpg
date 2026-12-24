package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import java.util.Optional;

/** Quem sabe o que a classe e a subclasse dão. O módulo de características responde; a ficha só pergunta. */
public interface FonteDasCaracteristicas {

    CaracteristicasDoPersonagem de(Personagem personagem);

    /** A subclasse que ele escolheu nesta classe. */
    Optional<Subclasse> subclasseDe(Personagem personagem, String classe);
}
