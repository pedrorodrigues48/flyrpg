package br.com.flyrpg.sistema;

import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import org.springframework.stereotype.Component;

/** Acha quem responde ao portal por cada sistema de RPG. */
@Component
public class Sistemas {

    private final PorSistema<SistemaDeRpg> porSistema;

    public Sistemas(List<SistemaDeRpg> todos) {
        porSistema = new PorSistema<>(todos);
    }

    public SistemaDeRpg de(Personagem personagem) {
        return de(personagem.getSistema());
    }

    public SistemaDeRpg de(Sistema sistema) {
        return porSistema.de(sistema);
    }
}
