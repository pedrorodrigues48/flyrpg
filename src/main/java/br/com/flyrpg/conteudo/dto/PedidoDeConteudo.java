package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.regras.dnd5e.Efeito;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

/** Criar ou editar um conteúdo. O que vai em "dados" depende do tipo. */
public record PedidoDeConteudo(
        @NotBlank(message = "Dê um nome") @Size(max = 80, message = "O nome pode ter até 80 caracteres")
        @Schema(example = "Lanterna do Faroleiro")
        String nome,

        @Size(max = 120, message = "A fonte pode ter até 120 caracteres")
        @Schema(description = "Opcional: o livro e a página", example = "Caderno da mesa, p. 3")
        String fonte,

        @NotNull(message = "Faltam os dados")
        @Schema(example = "{ \"pesoEmQuilos\": 1, \"preco\": { \"quantidade\": 5, \"moeda\": \"PO\" } }")
        Map<String, Object> dados,

        @Size(max = Efeito.MAXIMO_POR_CONTEUDO, message = "No máximo 20 efeitos")
        List<@NotNull(message = "Efeito vazio") Efeito> efeitos) {

    public PedidoDeConteudo {
        nome = nome == null ? null : nome.strip();
        fonte = fonte == null ? "" : fonte.strip();
        efeitos = efeitos == null ? List.of() : efeitos;
    }
}
