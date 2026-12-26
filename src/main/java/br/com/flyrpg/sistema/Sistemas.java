package br.com.flyrpg.sistema;

import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.Sistema;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Acha quem responde por cada sistema de RPG. */
@Component
public class Sistemas {

    private final Map<Sistema, SistemaDeRpg> porSistema = new EnumMap<>(Sistema.class);

    public Sistemas(List<SistemaDeRpg> todos) {
        todos.forEach(s -> porSistema.put(s.sistema(), s));
    }

    public SistemaDeRpg de(Personagem personagem) {
        return de(personagem.getSistema());
    }

    public SistemaDeRpg de(Sistema sistema) {
        SistemaDeRpg quem = porSistema.get(sistema);
        if (quem == null) {
            throw new IllegalStateException("Ninguém responde pelo sistema " + sistema);
        }
        return quem;
    }
}
