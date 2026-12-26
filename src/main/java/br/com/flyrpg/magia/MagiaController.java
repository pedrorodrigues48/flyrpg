package br.com.flyrpg.magia;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.magia.dto.ConjuracaoDto;
import br.com.flyrpg.magia.dto.MagiaRoladaDto;
import br.com.flyrpg.magia.dto.MagiasDto;
import br.com.flyrpg.magia.dto.PedidoDeConjuracao;
import br.com.flyrpg.magia.dto.PedidoDeMagias;
import br.com.flyrpg.magia.dto.PedidoDeRolagemDaMagia;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** As magias do personagem: CD, espaços, preparadas e concentração. */
@RestController
@RequestMapping("/api/personagens/{id}/magias")
public class MagiaController {

    private final MagiaService magias;

    public MagiaController(MagiaService magias) {
        this.magias = magias;
    }

    /** @param classe de quem tem mais de uma classe que conjura; sem ela, a primeira */
    @GetMapping
    public MagiasDto ver(UsuarioLogado eu, @PathVariable long id, @RequestParam(required = false) String classe) {
        return magias.ver(id, eu.id(), classe);
    }

    /** Troca a lista de truques e de magias preparadas (ou conhecidas). */
    @PutMapping
    public MagiasDto escolher(UsuarioLogado eu, @PathVariable long id, @RequestParam(required = false) String classe,
                              @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                                      examples = @ExampleObject(name = "Maga de nível 1", value = """
                                              { "truques": ["luz", "raio-de-fogo", "maos-magicas"],
                                                "magias": ["misseis-magicos", "detectar-magia", "sono"] }
                                              """)))
                              @RequestBody PedidoDeMagias pedido) {
        return magias.escolher(id, eu.id(), classe, pedido);
    }

    /** Conjura e, se a magia rola alguma coisa na hora, já rola o ataque, o dano ou a cura. */
    @PostMapping("/conjuracoes")
    public ConjuracaoDto conjurar(UsuarioLogado eu, @PathVariable long id,
                                  @Valid @RequestBody PedidoDeConjuracao pedido) {
        return magias.conjurar(id, eu.id(), pedido);
    }

    /** Rola de novo uma magia que já está ativa, sem gastar espaço nem mexer na concentração. */
    @PostMapping("/{codigo}/rolagens")
    @ResponseStatus(HttpStatus.CREATED)
    public MagiaRoladaDto rolar(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo,
                                @RequestBody PedidoDeRolagemDaMagia pedido) {
        return magias.rolar(id, eu.id(), codigo, pedido);
    }

    @DeleteMapping("/concentracao")
    public MagiasDto encerrarConcentracao(UsuarioLogado eu, @PathVariable long id,
                                          @RequestParam(required = false) String classe) {
        return magias.encerrarConcentracao(id, eu.id(), classe);
    }
}
