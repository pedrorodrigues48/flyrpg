package br.com.flyrpg.criacao;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.criacao.dto.EquipamentoInicialDto;
import br.com.flyrpg.criacao.dto.PedidoDeCriacaoCompleta;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CriacaoController {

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
              "atributosDaRaca": [],
              "equipamento": {
                "classe": [ { "opcao": 0 }, { "opcao": 0, "livres": ["machado-de-batalha"] }, { "opcao": 1 }, { "opcao": 0 } ],
                "antecedente": [ { "opcao": 0, "livres": ["amuleto-sagrado"] } ]
              }
            }
            """;

    private final CriacaoService criacao;

    public CriacaoController(CriacaoService criacao) {
        this.criacao = criacao;
    }

    /** Sem "equipamento", o personagem começa de mochila vazia. As opções estão em GET /api/compendio/equipamento-inicial. */
    @PostMapping("/api/personagens")
    @ResponseStatus(HttpStatus.CREATED)
    public PersonagemDto criar(UsuarioLogado eu,
                               @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                                       examples = @ExampleObject(name = "Thorin, anão guerreiro", value = EXEMPLO_THORIN)))
                               @RequestBody PedidoDeCriacaoCompleta pedido) {
        return criacao.criar(eu.id(), pedido);
    }

    /** O que a classe (ou o antecedente do SRD) dá, e o que se escolhe. Os antecedentes criados por alguém não têm: 404. */
    @GetMapping("/api/compendio/equipamento-inicial/{codigo}")
    public EquipamentoInicialDto equipamento(@PathVariable String codigo) {
        return criacao.equipamento(codigo);
    }
}
