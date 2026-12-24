package br.com.flyrpg.caracteristica.dto;

import br.com.flyrpg.personagem.dto.Referencia;
import br.com.flyrpg.regras.dnd5e.Caracteristica.TipoDeEscolha;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Contador;
import br.com.flyrpg.regras.dnd5e.Efeito.DescansoQueDevolve;
import java.util.List;

/**
 * O que o personagem ganhou de cada classe.
 *
 * @param daOrigem    o que a raça e o antecedente criados por alguém fazem
 * @param pendencias  o que falta escolher, em frases prontas
 * @param foraDaConta personagem antigo: o que a classe já dá e ainda não mudou os números dele
 */
public record CaracteristicasDto(List<DaClasse> classes, List<CaracteristicaDto> talentos,
                                 List<CaracteristicaDto> daOrigem,
                                 List<String> pendencias, List<String> foraDaConta) {

    /**
     * @param nomeDaSubclasse   como a classe chama a subclasse: "Caminho Primitivo"
     * @param subclasseNoNivel  o nível em que se escolhe
     * @param subclasse         null enquanto não escolheu
     * @param escolherSubclasse se já tem nível para escolher
     */
    public record DaClasse(Referencia classe, int nivel, String nomeDaSubclasse, int subclasseNoNivel,
                           SubclasseDto subclasse, boolean escolherSubclasse, List<CaracteristicaDto> caracteristicas) {
    }

    public record SubclasseDto(String codigo, String nome, String descricao) {
    }

    /** @param daSubclasse se vem da subclasse, e não da classe */
    public record CaracteristicaDto(String chave, String nome, int nivel, String descricao, boolean daSubclasse,
                                    List<UsoDto> contadores, EscolhaDto escolha) {
    }

    /**
     * @param total   null quando não tem limite
     * @param pontos  gasta vários de uma vez (ki, cura pelas mãos)
     * @param ativavel usar começa algo que dura até encerrar (Fúria)
     */
    public record UsoDto(String chave, String nome, Integer total, Integer restantes, boolean pontos,
                         DescansoQueDevolve descanso, boolean ativavel, boolean ativa) {

        public static UsoDto de(Contador c, String nome) {
            return new UsoDto(c.chave(), nome, c.semLimite() ? null : c.total(), c.semLimite() ? null : c.restantes(),
                    c.emPontos(), c.descanso(), c.ativavel(), c.ativa());
        }
    }

    /** @param quantas quantas dá para ter escolhidas neste nível */
    public record EscolhaDto(TipoDeEscolha tipo, int quantas, int faltam, List<EscolhidaDto> escolhidas) {
    }

    public record EscolhidaDto(String codigo, String nome, String descricao) {
    }
}
