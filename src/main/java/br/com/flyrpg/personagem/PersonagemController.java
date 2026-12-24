package br.com.flyrpg.personagem;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.personagem.dto.PedidoDePersonagem;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.personagem.dto.RolagemDeAtributosDto;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personagens")
public class PersonagemController {

    /** O exemplo do Swagger. O PersonagemApiTest cria um personagem com ele, pra garantir que funciona. */
    public static final String EXEMPLO_THORIN = """
            {
              "nome": "Thorin",
              "raca": "anao-da-colina",
              "classe": "guerreiro",
              "antecedente": "acolito",
              "metodo": "VALORES_PADRAO",
              "atributos": { "forca": 15, "destreza": 10, "constituicao": 14,
                             "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
              "periciasDaClasse": ["ATLETISMO", "PERCEPCAO"],
              "periciasDaRaca": [],
              "atributosDaRaca": []
            }
            """;

    private final PersonagemService personagens;

    public PersonagemController(PersonagemService personagens) {
        this.personagens = personagens;
    }

    /** Rola 4d6 seis vezes (descartando o menor) pro método de rolagem. */
    @PostMapping("/rolagens-de-atributos")
    @ResponseStatus(HttpStatus.CREATED)
    public RolagemDeAtributosDto rolarAtributos(UsuarioLogado eu) {
        return personagens.rolarAtributos(eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonagemDto criar(UsuarioLogado eu,
                               @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                                       examples = @ExampleObject(name = "Thorin, anão guerreiro", value = EXEMPLO_THORIN)))
                               @RequestBody PedidoDePersonagem pedido) {
        return personagens.criar(eu.id(), pedido);
    }

    @GetMapping
    public List<PersonagemDto> meus(UsuarioLogado eu) {
        return personagens.meus(eu.id());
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

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long id) {
        personagens.apagar(id, eu.id());
    }
}
