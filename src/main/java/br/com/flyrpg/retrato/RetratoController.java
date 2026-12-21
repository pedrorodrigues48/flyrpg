package br.com.flyrpg.retrato;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import java.util.Optional;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Retrato do personagem: o arquivo vai e volta cru (PNG, JPEG ou WebP), sem JSON. */
@RestController
@RequestMapping("/api/personagens/{id}/retrato")
public class RetratoController {

    private final RetratoService retratos;

    public RetratoController(RetratoService retratos) {
        this.retratos = retratos;
    }

    /** 200 com a imagem, ou 204 se o personagem ainda não tem retrato. */
    @GetMapping
    public ResponseEntity<byte[]> ver(UsuarioLogado eu, @PathVariable long id) {
        return resposta(retratos.ver(id, eu.id()));
    }

    /** A imagem crua, ou 204 sem corpo. */
    public static ResponseEntity<byte[]> resposta(Optional<Retrato> retrato) {
        return retrato
                .map(r -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(r.getTipo()))
                        .cacheControl(CacheControl.noCache().cachePrivate())
                        .body(r.getImagem()))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocar(UsuarioLogado eu, @PathVariable long id, @RequestBody byte[] imagem) {
        retratos.trocar(id, eu.id(), imagem);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void tirar(UsuarioLogado eu, @PathVariable long id) {
        retratos.tirar(id, eu.id());
    }
}
