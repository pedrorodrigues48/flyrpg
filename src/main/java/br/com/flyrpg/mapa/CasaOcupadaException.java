package br.com.flyrpg.mapa;

import br.com.flyrpg.comum.ErroDaApi;
import org.springframework.http.HttpStatus;

/** 409: já tem uma ficha nessa casa. */
public class CasaOcupadaException extends ErroDaApi {

    public CasaOcupadaException() {
        super(HttpStatus.CONFLICT, "Casa ocupada", "Já tem uma ficha nessa casa");
    }
}
