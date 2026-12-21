package br.com.flyrpg.comum;

import org.springframework.http.HttpStatus;

/**
 * Erro que vira uma resposta HTTP com código e mensagem certos.
 * Cada módulo cria os seus (ex.: EmailJaCadastradoException) estendendo este,
 * e o TratadorDeErros transforma todos no mesmo formato de JSON.
 */
public abstract class ErroDaApi extends RuntimeException {

    private final HttpStatus status;
    private final String titulo;

    protected ErroDaApi(HttpStatus status, String titulo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.titulo = titulo;
    }

    public HttpStatus status() {
        return status;
    }

    public String titulo() {
        return titulo;
    }
}
