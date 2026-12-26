package br.com.flyrpg.op;

import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.Livro;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.Trilha;
import java.util.Collection;

/** O livro com as listas inteiras, para a pessoa escolher. */
public interface LivroDoPortal extends Livro {

    Collection<OrigemDoAgente> origens();

    Collection<Trilha> trilhas();

    Collection<Ritual> rituais();

    Collection<ArmaDoAgente> armas();

    Collection<ItemDoAgente> itens();
}
