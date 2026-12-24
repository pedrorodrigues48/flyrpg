package br.com.flyrpg.nivel;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.nivel.dto.NivelDto;
import br.com.flyrpg.nivel.dto.PedidoDeAvanco;
import br.com.flyrpg.nivel.dto.PedidoDeSubidaDeNivel;
import br.com.flyrpg.nivel.dto.PedidoDeXp;
import br.com.flyrpg.nivel.dto.SubidaDeNivelDto;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personagens/{id}")
public class NivelController {

    private final NivelService niveis;

    public NivelController(NivelService niveis) {
        this.niveis = niveis;
    }

    /** Em que classes dá para subir e o que cada uma traz. */
    @GetMapping("/nivel")
    public NivelDto ver(UsuarioLogado eu, @PathVariable long id) {
        return niveis.ver(id, eu.id());
    }

    /** Sobe um nível: PV pela média ou rolado no servidor, em uma classe que já tem ou em uma nova. */
    @PostMapping("/subir-de-nivel")
    public SubidaDeNivelDto subir(UsuarioLogado eu, @PathVariable long id,
                                  @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                                          examples = @ExampleObject(name = "Pela média",
                                                  value = "{ \"metodoDePv\": \"MEDIA\" }")))
                                  @RequestBody PedidoDeSubidaDeNivel pedido) {
        return niveis.subir(id, eu.id(), pedido);
    }

    /** Volta ao que era antes do último nível: classes, atributos, perícias, talentos, escolhas e magias. */
    @PostMapping("/desfazer-nivel")
    public NivelDto desfazer(UsuarioLogado eu, @PathVariable long id) {
        return niveis.desfazer(id, eu.id());
    }

    @PutMapping("/avanco")
    public NivelDto mudarAvanco(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeAvanco pedido) {
        return niveis.mudarAvanco(id, eu.id(), pedido.avanco());
    }

    @PostMapping("/xp")
    public NivelDto ganharXp(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeXp pedido) {
        return niveis.ganharXp(id, eu.id(), pedido.quantidade());
    }
}
