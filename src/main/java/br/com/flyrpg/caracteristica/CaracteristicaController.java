package br.com.flyrpg.caracteristica;

import br.com.flyrpg.caracteristica.dto.CaracteristicasDto;
import br.com.flyrpg.caracteristica.dto.OpcoesDto;
import br.com.flyrpg.caracteristica.dto.PedidoDeEscolha;
import br.com.flyrpg.caracteristica.dto.PedidoDeSubclasse;
import br.com.flyrpg.caracteristica.dto.PedidoDeUsoDeCaracteristica;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** As características de classe e de subclasse do personagem. A chave vai no corpo, porque tem barra. */
@RestController
@RequestMapping("/api/personagens/{id}")
public class CaracteristicaController {

    private final CaracteristicaService caracteristicas;

    public CaracteristicaController(CaracteristicaService caracteristicas) {
        this.caracteristicas = caracteristicas;
    }

    @GetMapping("/caracteristicas")
    public CaracteristicasDto ver(UsuarioLogado eu, @PathVariable long id) {
        return caracteristicas.ver(id, eu.id());
    }

    @PutMapping("/subclasse")
    public CaracteristicasDto escolherSubclasse(UsuarioLogado eu, @PathVariable long id,
                                                @Valid @RequestBody PedidoDeSubclasse pedido) {
        return caracteristicas.escolherSubclasse(id, eu.id(), pedido.subclasse());
    }

    @GetMapping("/caracteristicas/opcoes")
    public OpcoesDto opcoes(UsuarioLogado eu, @PathVariable long id, @RequestParam String chave) {
        return caracteristicas.opcoes(id, eu.id(), chave);
    }

    @PutMapping("/caracteristicas/escolhas")
    public CaracteristicasDto escolher(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeEscolha pedido) {
        return caracteristicas.escolher(id, eu.id(), pedido.chave(), pedido.opcoes());
    }

    /** Gasta usos. Na que se ativa (Fúria), também começa. */
    @PostMapping("/caracteristicas/usar")
    public CaracteristicasDto usar(UsuarioLogado eu, @PathVariable long id,
                                   @Valid @RequestBody PedidoDeUsoDeCaracteristica pedido) {
        return caracteristicas.usar(id, eu.id(), pedido.chave(), pedido.quantidade());
    }

    @PostMapping("/caracteristicas/devolver")
    public CaracteristicasDto devolver(UsuarioLogado eu, @PathVariable long id,
                                       @Valid @RequestBody PedidoDeUsoDeCaracteristica pedido) {
        return caracteristicas.devolver(id, eu.id(), pedido.chave(), pedido.quantidade());
    }

    @PostMapping("/caracteristicas/encerrar")
    public CaracteristicasDto encerrar(UsuarioLogado eu, @PathVariable long id,
                                       @Valid @RequestBody PedidoDeUsoDeCaracteristica pedido) {
        return caracteristicas.encerrar(id, eu.id(), pedido.chave());
    }

    /** Personagem de antes das características: aceita que elas mudem os números da ficha. */
    @PostMapping("/caracteristicas/aplicar")
    public CaracteristicasDto aplicar(UsuarioLogado eu, @PathVariable long id) {
        return caracteristicas.aplicar(id, eu.id());
    }
}
