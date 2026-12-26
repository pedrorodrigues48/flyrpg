package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.Interludio;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Ritual;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** O que a ficha manda para a API. */
public final class PedidosDoAgente {

    private PedidosDoAgente() {
    }

    public enum AcaoNosRecursos {
        DANO, CURA, PV_TEMPORARIOS, PERDER_SANIDADE, RECUPERAR_SANIDADE, GASTAR_PE, RECUPERAR_PE,
        COMECAR_TURNO, ESTABILIZAR, ACALMAR, FIM_DA_CENA
    }

    public record MudancaNosRecursos(
            @NotNull(message = "Diga o que mudar")
            AcaoNosRecursos acao,

            @Min(value = 0, message = "O valor não pode ser negativo")
            @Max(value = 9999, message = "O valor vai até 9999")
            int valor) {
    }

    public record CondicaoPedida(@NotNull(message = "Diga qual condição") Condicao condicao) {
    }

    /** Do catálogo, pelo código; ou livre, com nome, espaços e categoria. */
    public record ItemNovo(
            String codigo,

            @Size(max = 60, message = "O nome pode ter até 60 letras")
            String nome,

            @Min(value = 0, message = "Os espaços não podem ser negativos")
            @Max(value = 99, message = "Os espaços vão até 99")
            int espacos,

            @Min(value = 0, message = "A categoria vai de 0 a IV")
            @Max(value = 4, message = "A categoria vai de 0 a IV")
            int categoria,

            @Min(value = 1, message = "A quantidade começa em 1")
            @Max(value = 99, message = "A quantidade vai até 99")
            int quantidade) {
    }

    /** Só muda o que vier. */
    public record MudancaNoItem(
            @Min(value = 1, message = "A quantidade começa em 1")
            @Max(value = 99, message = "A quantidade vai até 99")
            Integer quantidade,

            Boolean emUso, Pericia pericia,

            @Size(max = 200, message = "A nota pode ter até 200 letras")
            String nota) {
    }

    public record Prestigio(
            @Min(value = 0, message = "O prestígio não pode ser negativo")
            @Max(value = 9999, message = "O prestígio vai até 9999")
            int pontos) {
    }

    /** @param dadosAMais uma ajuda ou penalidade do momento */
    public record RolagemDeAtributo(
            @Min(value = -10, message = "São dados demais")
            @Max(value = 10, message = "São dados demais")
            int dadosAMais,

            @Min(value = -50, message = "O bônus vai de -50 a 50")
            @Max(value = 50, message = "O bônus vai de -50 a 50")
            int bonus) {
    }

    /**
     * @param dadosAMais uma ajuda ou penalidade do momento
     * @param pe         o que gasta com o Perito; 0 para não usar
     */
    public record RolagemDePericia(
            @Min(value = -10, message = "São dados demais")
            @Max(value = 10, message = "São dados demais")
            int dadosAMais,

            @Min(value = -50, message = "O bônus vai de -50 a 50")
            @Max(value = 50, message = "O bônus vai de -50 a 50")
            int bonus,

            int pe) {
    }

    /**
     * @param ataque           a posição na lista de ataques da ficha
     * @param especialNoAtaque quanto do Ataque Especial vai para acertar
     * @param especialNoDano   quanto vai para o dano
     */
    public record RolagemDeAtaque(
            @Min(value = 0, message = "Esse ataque não existe")
            int ataque,

            @Min(value = -10, message = "São dados demais")
            @Max(value = 10, message = "São dados demais")
            int dadosAMais,

            @Min(value = 0, message = "O Ataque Especial não tira bônus")
            int especialNoAtaque,

            @Min(value = 0, message = "O Ataque Especial não tira bônus")
            int especialNoDano) {
    }

    public record Conjuracao(Ritual.Forma forma) {

        public Conjuracao {
            forma = forma == null ? Ritual.Forma.PADRAO : forma;
        }
    }

    /** @param relaxando quantas pessoas relaxam juntas, contando esta */
    public record Descanso(Set<Interludio.Acao> acoes, Interludio.Conforto conforto,
                           @Min(value = 0, message = "Não dá para relaxar com menos gente que isso")
                           @Max(value = 20, message = "É gente demais")
                           int relaxando) {

        public Descanso {
            acoes = acoes == null ? Set.of() : Set.copyOf(acoes);
            conforto = conforto == null ? Interludio.Conforto.NORMAL : conforto;
        }
    }
}
