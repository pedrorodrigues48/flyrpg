package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.Atributos;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Pericia;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/** O que a criação manda. Na prévia, o que ainda não foi escolhido vem vazio. */
public record PedidoDeAgente(
        @Size(max = NOME, message = "O nome pode ter até 60 letras")
        String nome,

        @Size(max = 200, message = "O conceito pode ter até 200 letras")
        String conceito,

        Atributos atributos, String origem, Classe classe, Set<Pericia> pericias, Set<Pericia> peritas,
        List<String> rituais, String poderParanormal,

        @Size(max = 60, message = "São itens demais")
        List<@jakarta.validation.Valid ItemPedido> itens) {

    public static final int NOME = 60;

    public PedidoDeAgente {
        itens = itens == null ? List.of() : itens;
        conceito = conceito == null || conceito.isBlank() ? null : conceito.strip();
    }

    /** @param pericia só na vestimenta e no utensílio */
    public record ItemPedido(
            @NotBlank(message = "Diga qual é o item")
            String codigo,

            @Min(value = 1, message = "A quantidade começa em 1")
            @Max(value = 99, message = "A quantidade vai até 99")
            int quantidade,

            Pericia pericia) {
    }
}
