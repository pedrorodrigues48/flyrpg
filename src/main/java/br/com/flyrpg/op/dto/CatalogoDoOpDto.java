package br.com.flyrpg.op.dto;

import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.regras.op.Ameaca;
import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Poder;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.Trilha;
import java.util.Collection;
import java.util.List;

/** Tudo o que as telas do OP escolhem e consultam, numa resposta só: cabe guardado para usar sem internet. */
public record CatalogoDoOpDto(List<ClasseDoOpDto> classes, List<PericiaDoOpDto> pericias, List<CondicaoDoOpDto> condicoes,
                              List<PatenteDoOpDto> patentes, List<OpcaoDoOpDto> proficiencias, List<TipoDeEfeitoDoOpDto> efeitos,
                              Collection<OrigemDoAgente> origens, Collection<Poder> poderes, Collection<Trilha> trilhas,
                              Collection<Ritual> rituais, Collection<ArmaDoAgente> armas, Collection<ItemDoAgente> itens,
                              List<Ameaca> ameacas, List<OpcaoDoOpDto> danos, List<OpcaoDoOpDto> tamanhos, List<ProprioDto> proprios) {

    /** De quem é cada coisa das listas que alguém criou: o que não está aqui já vem no FlyRPG. */
    public record ProprioDto(String codigo, Long id, String nome, ConteudoDto.DeOnde origem, String fonte) {
    }

    /** @param resumo a frase curta que aparece antes de abrir a descrição; nula quando a descrição já é curta */
    public record ClasseDoOpDto(String codigo, String nome, String resumo, String descricao, int pv, int pvPorNex, int pe,
                                int sanidade, int sanidadePorNex, List<String> sabeUsar, String habilidade,
                                String oQueAHabilidadeFaz) {
    }

    public record PericiaDoOpDto(String codigo, String nome, String atributo, String siglaDoAtributo, boolean soTreinada,
                                 boolean sofreComCarga) {
    }

    public record CondicaoDoOpDto(String codigo, String nome, String descricao) {
    }

    public record OpcaoDoOpDto(String codigo, String nome) {
    }

    public record PatenteDoOpDto(String codigo, String nome, int prestigio, String credito, List<Integer> porCategoria) {
    }

    /** Um tipo de efeito que quem cria conteúdo pode usar. */
    public record TipoDeEfeitoDoOpDto(String codigo, String nome) {
    }
}
