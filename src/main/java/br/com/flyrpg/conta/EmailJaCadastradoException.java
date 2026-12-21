package br.com.flyrpg.conta;

import br.com.flyrpg.comum.ErroDaApi;
import org.springframework.http.HttpStatus;

/** 409: já existe conta com esse e-mail. */
public class EmailJaCadastradoException extends ErroDaApi {

    public EmailJaCadastradoException(String email) {
        super(HttpStatus.CONFLICT, "E-mail já cadastrado", "Já existe uma conta com o e-mail " + email);
    }
}
