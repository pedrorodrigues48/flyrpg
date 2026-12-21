package br.com.flyrpg.comum;

import org.springframework.http.HttpStatus;

/** 404: o que foi pedido não existe (ou não é de quem pediu). */
public class NaoEncontradoException extends ErroDaApi {

    public NaoEncontradoException(String mensagem) {
        super(HttpStatus.NOT_FOUND, "Não encontrado", mensagem);
    }
}
