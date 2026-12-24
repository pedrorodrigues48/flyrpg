package br.com.flyrpg.conta;

import br.com.flyrpg.comum.ErroDaApi;
import org.springframework.http.HttpStatus;

/** 403, e não 401: o login continua valendo, só a senha digitada está errada. */
public class SenhaAtualErradaException extends ErroDaApi {

    public SenhaAtualErradaException() {
        super(HttpStatus.FORBIDDEN, "Senha errada", "A senha atual não confere");
    }
}
