package br.com.flyrpg.bestiario.dto;

import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record PedidoDeMonstro(
        @NotBlank(message = "Dê um nome ao monstro") @Size(max = 80, message = "O nome pode ter até 80 caracteres")
        @Schema(example = "Goblin Chefe")
        String nome,

        @NotBlank(message = "Informe o tamanho") @Size(max = 30) @Schema(example = "Pequeno")
        String tamanho,

        @NotBlank(message = "Informe o tipo") @Size(max = 60) @Schema(example = "Humanoide (goblinoide)")
        String tipo,

        @Size(max = 60) String alinhamento,

        @Min(value = 1, message = "A CA vai de 1 a 40") @Max(value = 40, message = "A CA vai de 1 a 40")
        int classeDeArmadura,

        @Min(value = 1, message = "O PV vai de 1 a 9999") @Max(value = 9999, message = "O PV vai de 1 a 9999")
        int pv,

        @Size(max = 30) @Schema(example = "2d6+2") String dadosDeVida,

        @Min(value = 0, message = "O deslocamento não pode ser negativo")
        @Max(value = 500, message = "O deslocamento vai até 500 pés")
        @Schema(description = "Em pés", example = "30")
        int deslocamento,

        @Min(value = 1, message = "Força vai de 1 a 30") @Max(value = 30, message = "Força vai de 1 a 30") int forca,
        @Min(value = 1, message = "Destreza vai de 1 a 30") @Max(value = 30, message = "Destreza vai de 1 a 30") int destreza,
        @Min(value = 1, message = "Constituição vai de 1 a 30") @Max(value = 30, message = "Constituição vai de 1 a 30") int constituicao,
        @Min(value = 1, message = "Inteligência vai de 1 a 30") @Max(value = 30, message = "Inteligência vai de 1 a 30") int inteligencia,
        @Min(value = 1, message = "Sabedoria vai de 1 a 30") @Max(value = 30, message = "Sabedoria vai de 1 a 30") int sabedoria,
        @Min(value = 1, message = "Carisma vai de 1 a 30") @Max(value = 30, message = "Carisma vai de 1 a 30") int carisma,

        @NotNull(message = "Informe o nível de desafio") @Schema(example = "1/2")
        String nd,

        @Size(max = 20_000, message = "Ações e traços podem ter até 20 mil caracteres")
        String acoes,

        @Size(max = 120, message = "A fonte pode ter até 120 caracteres")
        @Schema(description = "Opcional: o livro e a página")
        String fonte) {

    public PedidoDeMonstro {
        nome = nome == null ? null : nome.strip();
        alinhamento = alinhamento == null ? "" : alinhamento.strip();
        dadosDeVida = dadosDeVida == null ? "" : dadosDeVida.strip();
        acoes = acoes == null ? "" : acoes;
    }

    /** O mesmo pedido no formato da tabela conteudo, que guarda qualquer tipo. */
    public PedidoDeConteudo paraConteudo() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("tamanho", tamanho);
        dados.put("tipo", tipo);
        dados.put("alinhamento", alinhamento);
        dados.put("classeDeArmadura", classeDeArmadura);
        dados.put("pv", pv);
        dados.put("dadosDeVida", dadosDeVida);
        dados.put("deslocamento", deslocamento);
        dados.put("atributos", Map.of("forca", forca, "destreza", destreza, "constituicao", constituicao,
                "inteligencia", inteligencia, "sabedoria", sabedoria, "carisma", carisma));
        dados.put("nd", nd);
        dados.put("acoes", acoes);
        return new PedidoDeConteudo(nome, fonte, dados, List.of());
    }
}
