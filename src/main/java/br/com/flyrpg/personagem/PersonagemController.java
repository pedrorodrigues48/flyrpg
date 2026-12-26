package br.com.flyrpg.personagem;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.personagem.dto.PedidoDePrevia;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.personagem.dto.PreviaDto;
import br.com.flyrpg.personagem.dto.RolagemDeAtributosDto;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Criar fica no CriacaoController, que também entrega o equipamento. */
@RestController
@RequestMapping("/api/personagens")
public class PersonagemController {

    private final PersonagemService personagens;
    private final Personagens todos;
    private final PreviaService previas;

    public PersonagemController(PersonagemService personagens, Personagens todos, PreviaService previas) {
        this.personagens = personagens;
        this.todos = todos;
        this.previas = previas;
    }

    /** Rola 4d6 seis vezes (descartando o menor) pro método de rolagem. */
    @PostMapping("/rolagens-de-atributos")
    @ResponseStatus(HttpStatus.CREATED)
    public RolagemDeAtributosDto rolarAtributos(UsuarioLogado eu) {
        return personagens.rolarAtributos(eu.id());
    }

    @GetMapping
    public List<PersonagemDto> meus(UsuarioLogado eu) {
        return personagens.meus(eu.id());
    }

    /** A ficha tomando forma na criação, com o que já foi escolhido. Não grava nada. */
    @GetMapping("/previa")
    public PreviaDto previa(UsuarioLogado eu, PedidoDePrevia pedido) {
        return previas.ver(eu.id(), pedido);
    }

    @GetMapping("/{id}")
    public PersonagemDto buscar(UsuarioLogado eu, @PathVariable long id) {
        return personagens.buscar(id, eu.id());
    }

    /** Modificadores, perícias, salvaguardas, CA, PV máximo, iniciativa...: tudo calculado na hora. */
    @GetMapping("/{id}/ficha")
    public FichaDto ficha(UsuarioLogado eu, @PathVariable long id) {
        return personagens.ficha(id, eu.id());
    }

    /** De que sistema é: para abrir a ficha no lugar certo, seja qual for o endereço. */
    @GetMapping("/{id}/sistema")
    public SistemaDoPersonagem sistema(UsuarioLogado eu, @PathVariable long id) {
        return new SistemaDoPersonagem(todos.doDono(id, eu.id()).getSistema());
    }

    public record SistemaDoPersonagem(Sistema sistema) {
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long id) {
        todos.apagar(id, eu.id());
    }
}
