package br.com.flyrpg.conta;

import br.com.flyrpg.comum.ErroDaApi;
import org.springframework.http.HttpStatus;

/**
 * 401: e-mail ou senha errados. A mensagem é a mesma nos dois casos, pra
 * ninguém descobrir quais e-mails têm conta tentando logar.
 */
public class CredenciaisInvalidasException extends ErroDaApi {

    public CredenciaisInvalidasException() {
        super(HttpStatus.UNAUTHORIZED, "Não deu pra entrar", "E-mail ou senha errados");
    }
}
