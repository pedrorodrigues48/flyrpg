package br.com.flyrpg.op;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.ferramentas.Tabelas.Tabela;
import br.com.flyrpg.op.GeradoresDoOp.Tipo;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.Nex;
import br.com.flyrpg.regras.op.Patente;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Ferramentas rápidas do mestre no OP. As tabelas saem do motor de regras: um número muda num lugar só. */
@RestController
@RequestMapping("/api/op/ferramentas")
public class FerramentasDoOpController {

    private static final int MAXIMO_POR_PEDIDO = 10;

    public record Gerador(Tipo codigo, String nome) {
    }

    private static final List<Tabela> TABELAS = List.of(
            new Tabela("condicoes", "Condições", "Efeitos iguais não somam: vale o mais forte.", List.of("Condição", "O que faz"),
                    Arrays.stream(Condicao.values()).map(c -> List.of(c.nome(), CatalogoPronto.UNICO.descricao(c))).toList()),
            new Tabela("nex", "O que vem em cada NEX", "O limite é quanto dá para gastar de PE num turno.",
                    List.of("NEX", "Limite de PE", "Ganha"),
                    IntStream.rangeClosed(1, Nex.ULTIMO_PASSO).mapToObj(p -> List.of(Nex.porcento(p) + "%", "" + Nex.limiteDePe(p),
                            p == 1 ? "A criação" : Nex.ganhosDo(p).stream().map(Nex.Ganho::nome).collect(Collectors.joining(", ")))).toList()),
            new Tabela("patentes", "Patentes", "Quantos itens de cada categoria a pessoa pode levar. Categoria 0 não tem limite.",
                    List.of("Patente", "Prestígio", "Crédito", "I", "II", "III", "IV"),
                    Arrays.stream(Patente.values()).map(p -> {
                        List<String> linha = new java.util.ArrayList<>(List.of(p.nome(), "" + p.prestigio(), p.credito()));
                        p.porCategoria().forEach(n -> linha.add(n == 0 ? "—" : "" + n));
                        return List.copyOf(linha);
                    }).toList()));

    private final FonteAleatoria fonte;

    public FerramentasDoOpController(FonteAleatoria fonte) {
        this.fonte = fonte;
    }

    @GetMapping("/tabelas")
    public List<Tabela> tabelas() {
        return TABELAS;
    }

    @GetMapping("/geradores")
    public List<Gerador> geradores() {
        return Arrays.stream(Tipo.values()).map(t -> new Gerador(t, t.rotulo())).toList();
    }

    /** Sorteia de 1 a 10 resultados. */
    @GetMapping("/geradores/{tipo}")
    public List<String> gerar(@PathVariable Tipo tipo, @RequestParam(defaultValue = "5") int quantidade) {
        int quantas = Math.max(1, Math.min(MAXIMO_POR_PEDIDO, quantidade));
        return IntStream.range(0, quantas).mapToObj(i -> GeradoresDoOp.gerar(tipo, fonte)).toList();
    }
}
