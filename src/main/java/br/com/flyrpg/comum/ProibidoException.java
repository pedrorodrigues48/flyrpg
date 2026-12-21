package br.com.flyrpg.comum;

import org.springframework.http.HttpStatus;

/** 403: existe, mas quem pediu não pode mexer. */
public class ProibidoException extends ErroDaApi {

    public ProibidoException(String mensagem) {
        super(HttpStatus.FORBIDDEN, "Sem permissão", mensagem);
    }
}
