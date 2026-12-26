package br.com.flyrpg.op;

import br.com.flyrpg.regras.op.Livro;
import org.springframework.stereotype.Service;

/** O livro de cada pessoa: o que já vem no FlyRPG. */
@Service
public class Estante {

    /** O que esta pessoa pode escolher. */
    public Livro para(long usuarioId) {
        return CatalogoPronto.UNICO;
    }

    /** O que uma ficha já usa, mesmo que quem criou tenha apagado. */
    public Livro emUso(PersonagemOp personagem) {
        return CatalogoPronto.UNICO;
    }
}
