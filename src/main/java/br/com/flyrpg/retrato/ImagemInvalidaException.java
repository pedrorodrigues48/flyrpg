package br.com.flyrpg.retrato;

import br.com.flyrpg.comum.ErroDaApi;
import org.springframework.http.HttpStatus;

/** 422: o arquivo enviado não serve de retrato. */
public class ImagemInvalidaException extends ErroDaApi {

    public ImagemInvalidaException(String mensagem) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "Imagem inválida", mensagem);
    }
}
