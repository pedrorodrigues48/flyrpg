package br.com.flyrpg.compendio;

import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.Armadura;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Ferramentas;
import br.com.flyrpg.regras.dnd5e.srd.Idiomas;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * O conteúdo do SRD 5.1 que o FlyRPG já conhece, pra montar o personagem.
 * É público (não precisa de login). Na Etapa D vira um compêndio pesquisável.
 */
@RestController
@RequestMapping("/api/compendio")
public class CompendioController {

    private final ConteudoService conteudos;

    public CompendioController(ConteudoService conteudos) {
        this.conteudos = conteudos;
    }

    /** Um item do catálogo, com o peso na unidade pedida. Os itens mágicos não têm preço. */
    public record ItemDoCompendio(String codigo, String nome, CategoriaDeItem categoria, double peso,
                                  UnidadeDePeso unidade, Preco preco) {
    }

    public record Opcao(String codigo, String nome) {
    }

    @GetMapping("/racas")
    public List<Raca> racas() {
        return Racas.todas();
    }

    @GetMapping("/classes")
    public List<Classe> classes() {
        return Classes.todas();
    }

    @GetMapping("/antecedentes")
    public List<Antecedente> antecedentes() {
        return Antecedentes.todos();
    }

    @GetMapping("/idiomas")
    public List<Opcao> idiomas() {
        return Idiomas.todos().entrySet().stream().map(i -> new Opcao(i.getKey(), i.getValue())).toList();
    }

    @GetMapping("/ferramentas")
    public List<Opcao> ferramentas() {
        return Ferramentas.todas().stream().map(f -> new Opcao(f.codigo(), f.nome())).toList();
    }

    @GetMapping("/pericias")
    public List<Opcao> pericias() {
        return Arrays.stream(Pericia.values()).map(pericia -> new Opcao(pericia.name(), pericia.nome())).toList();
    }

    @GetMapping("/condicoes")
    public List<Opcao> condicoes() {
        return Arrays.stream(Condicao.values()).map(condicao -> new Opcao(condicao.name(), condicao.nome())).toList();
    }

    @GetMapping("/armaduras")
    public List<Armadura> armaduras() {
        return conteudos.doSrd(TipoDeConteudo.ITEM).stream()
                .map(conteudo -> conteudos.paraRegra(conteudo, Item.class))
                .filter(item -> item.armadura() != null && item.magico() == null)
                .map(Item::comoArmadura)
                .toList();
    }

    /** Equipamentos, armas, munição, armaduras e itens mágicos. */
    @GetMapping("/itens")
    public List<ItemDoCompendio> itens(@RequestParam(defaultValue = "KG") UnidadeDePeso unidade) {
        return conteudos.doSrd(TipoDeConteudo.ITEM).stream()
                .map(conteudo -> conteudos.paraRegra(conteudo, Item.class))
                .map(item -> new ItemDoCompendio(item.codigo(), item.nome(), item.categoria(),
                        unidade.deLibras(item.pesoEmLibras()), unidade, item.preco()))
                .toList();
    }

    /**
     * @param classe        só as magias desta classe (ex.: mago)
     * @param circuloMaximo até este círculo (0 = só truques)
     */
    @GetMapping("/magias")
    public List<Magia> magias(@RequestParam(required = false) String classe,
                              @RequestParam(defaultValue = "9") int circuloMaximo) {
        return conteudos.doSrd(TipoDeConteudo.MAGIA).stream()
                .map(conteudo -> conteudos.paraRegra(conteudo, Magia.class))
                .filter(magia -> classe == null || magia.daClasse(classe))
                .filter(magia -> magia.circulo() <= circuloMaximo)
                .toList();
    }
}
