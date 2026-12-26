package br.com.flyrpg.conta;

/** Os tokens desta pessoa deixaram de valer. A mesa ao vivo fecha as conexões que ela tinha abertas. */
public record LoginsDerrubados(long usuarioId) {
}
