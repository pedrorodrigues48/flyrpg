package br.com.flyrpg.op.dto;

import br.com.flyrpg.combate.dto.CombateDto;
import br.com.flyrpg.conteudo.dto.SemAprovacaoDto;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.op.DanoDoOp;
import br.com.flyrpg.regras.op.DanoNoOp;
import br.com.flyrpg.regras.op.Teste;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** O que o mestre pede e recebe na campanha do OP. */
public final class MesaDoOp {

    private MesaDoOp() {
    }

    /**
     * Um agente do grupo no Escudo do Mestre.
     *
     * @param nexLiberadoAte até que NEX o mestre já deu; null se não há nada para escolher
     * @param esquiva     null sem treino em Reflexos
     * @param bloqueio    null sem treino em Fortitude
     * @param semAprovacao o que ele usa, criado por alguém, que o mestre não aprovou
     */
    public record LinhaDoEscudo(long membroId, String jogador, long personagemId, String nome, String classe,
                                String codigoDaClasse, int nex, int nexLiberado, Integer nexLiberadoAte, int pv, int pvMaximo, int pvTemporarios,
                                FaixaDePv faixa, int sanidade, int sanidadeMaxima, int pe, int peMaximo, int limiteDePe,
                                int defesa, Integer esquiva, Integer bloqueio, Teste iniciativa, Teste percepcao,
                                Teste vontade, double deslocamento, int prestigio, String patente, List<String> condicoes,
                                List<SemAprovacaoDto> semAprovacao) {
    }

    /**
     * @param dadosAMais uma ajuda ou penalidade do momento
     * @param naVistaDaMesa se os jogadores veem a rolagem no histórico; sem isso, só o mestre vê
     */
    public record PedidoDeAcao(
            @Min(value = -10, message = "São dados demais")
            @Max(value = 10, message = "São dados demais")
            int dadosAMais,

            boolean naVistaDaMesa) {
    }

    /**
     * @param teste   null se a ação não é um ataque
     * @param critico o d20 chegou na margem: os dados do dano já vieram multiplicados
     * @param dano    null se a ação não causa dano
     */
    public record AcaoRolada(long combatenteId, String nome, RolagemDto teste, boolean critico, RolagemDto dano,
                             DanoDoOp tipoDeDano) {
    }

    /** O susto de ver a ameaça. O mestre aplica depois, em quem não passou. */
    public record PresencaRolada(long combatenteId, String nome, int dt, RolagemDto dano, List<Abalado> grupo) {

        /**
         * @param imune   o NEX já não se abala; não rola
         * @param vontade null se é imune
         */
        public record Abalado(long combatenteId, String nome, boolean imune, RolagemDto vontade, boolean passou) {
        }
    }

    public record PedidoDeDanoNoOp(
            @NotEmpty(message = "Escolha pelo menos um alvo") @Size(max = 60, message = "Até 60 alvos por vez")
            List<@Valid @NotNull Alvo> alvos,

            @NotEmpty(message = "Informe o dano") @Size(max = 12, message = "Até 12 danos por vez")
            List<@Valid @NotNull Valor> danos) {

        public record Alvo(long combatenteId, boolean metade) {
        }

        /** @param tipo null se não importa */
        public record Valor(@Min(value = 0, message = "O dano não pode ser negativo")
                            @Max(value = 9999, message = "O dano vai até 9999") int valor, DanoDoOp tipo) {
        }
    }

    public record DanoAplicado(CombateDto combate, List<NoAlvo> alvos) {

        /**
         * @param pv       o que saiu dos PV, com os temporários
         * @param sanidade o que saiu da Sanidade; só nos agentes
         * @param aviso    "Morrendo", "Enlouquecendo"... se foi este golpe que levou a isso; senão null
         */
        public record NoAlvo(long combatenteId, String nome, List<DanoNoOp.Sofrido> danos, int pv, int sanidade, String aviso) {
        }
    }

    /**
     * @param membros   quem recebe
     * @param passos    quantos passos de NEX a pessoa ganha para escolher na ficha
     * @param prestigio soma no que ela já tem; negativo tira
     */
    public record PedidoDeRecompensaDoOp(
            @NotEmpty(message = "Escolha quem recebe") List<@NotNull Long> membros,

            @Min(value = 0, message = "O NEX só aumenta")
            @Max(value = 19, message = "É NEX demais")
            int passos,

            @Min(value = -999, message = "O prestígio vai de -999 a 999")
            @Max(value = 999, message = "O prestígio vai de -999 a 999")
            int prestigio) {
    }
}
