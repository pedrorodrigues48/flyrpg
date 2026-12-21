package br.com.flyrpg.ferramentas;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.ferramentas.Geradores.Tipo;
import br.com.flyrpg.ferramentas.Tabelas.Tabela;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Ferramentas rápidas do mestre. Públicas, como o resto do compêndio. */
@RestController
@RequestMapping("/api/compendio")
public class FerramentasController {

    private static final int MAXIMO_POR_PEDIDO = 10;

    /** Um gerador disponível. */
    public record Gerador(Tipo codigo, String nome) {
    }

    private final FonteAleatoria fonte;

    public FerramentasController(FonteAleatoria fonte) {
        this.fonte = fonte;
    }

    @GetMapping("/tabelas")
    public List<Tabela> tabelas() {
        return Tabelas.todas();
    }

    @GetMapping("/geradores")
    public List<Gerador> geradores() {
        return Arrays.stream(Tipo.values()).map(t -> new Gerador(t, t.rotulo())).toList();
    }

    /** Sorteia de 1 a 10 resultados. */
    @GetMapping("/geradores/{tipo}")
    public List<String> gerar(@PathVariable Tipo tipo, @RequestParam(defaultValue = "5") int quantidade) {
        int quantas = Math.max(1, Math.min(MAXIMO_POR_PEDIDO, quantidade));
        return IntStream.range(0, quantas).mapToObj(i -> Geradores.gerar(tipo, fonte)).toList();
    }
}
