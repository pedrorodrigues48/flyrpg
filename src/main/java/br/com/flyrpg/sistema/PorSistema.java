package br.com.flyrpg.sistema;

import br.com.flyrpg.regras.Sistema;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Acha quem responde por cada sistema. */
public final class PorSistema<T extends DeUmSistema> {

    private final Map<Sistema, T> porSistema = new EnumMap<>(Sistema.class);

    public PorSistema(List<T> todos) {
        todos.forEach(s -> porSistema.put(s.sistema(), s));
    }

    public T de(Sistema sistema) {
        T quem = porSistema.get(sistema);
        if (quem == null) {
            throw new IllegalStateException("Ninguém responde pelo sistema " + sistema);
        }
        return quem;
    }
}
