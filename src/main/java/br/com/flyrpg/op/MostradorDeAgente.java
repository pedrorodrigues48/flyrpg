package br.com.flyrpg.op;

import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.AgenteDto.CondicaoNaFichaDto;
import br.com.flyrpg.op.dto.AgenteDto.HabilidadeDto;
import br.com.flyrpg.op.dto.AgenteDto.ItemNaFichaDto;
import br.com.flyrpg.op.dto.AgenteDto.RitualNaFichaDto;
import br.com.flyrpg.op.dto.AgenteNaListaDto;
import br.com.flyrpg.regras.dnd5e.CodigoProprio;
import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.CalculadoraDoAgente;
import br.com.flyrpg.regras.op.CustoDoRitual;
import br.com.flyrpg.regras.op.FichaDoAgente;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.Livro;
import br.com.flyrpg.regras.op.Nex;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Poder;
import br.com.flyrpg.regras.op.SubidaDeNex;
import br.com.flyrpg.regras.op.Trilha;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Junta as escolhas, as contas e os textos do agente para a tela. */
final class MostradorDeAgente {

    private MostradorDeAgente() {
    }

    static AgenteDto mostrar(PersonagemOp personagem, Livro livro) {
        Agente agente = personagem.getFicha();
        FichaDoAgente ficha = CalculadoraDoAgente.calcular(agente, livro);
        return new AgenteDto(personagem.getId(), personagem.getNome(), agente.classe().nome(),
                livro.origem(agente.origem()).map(OrigemDoAgente::nome).orElse(null),
                trilha(agente.trilha(), livro).map(Trilha::nome).orElse(null), agente, ficha,
                habilidades(agente, livro), HabilidadeDaClasse.usos(agente.classe(), agente.passo()),
                agente.rituais().stream().map(livro::ritual).flatMap(Optional::stream)
                        .sorted(Comparator.comparing((br.com.flyrpg.regras.op.Ritual r) -> r.circulo())
                                .thenComparing(br.com.flyrpg.regras.op.Ritual::nome))
                        .map(r -> new RitualNaFichaDto(r, CustoDoRitual.formas(r, agente),
                                ficha.dtDosRituais() + CustoDoRitual.dtAMais(r, agente))).toList(),
                agente.itens().stream().map(i -> item(i, livro)).toList(),
                agente.condicoes().stream().sorted().map(c -> new CondicaoNaFichaDto(c.name(), c.nome(),
                        CatalogoPronto.UNICO.descricao(c))).toList(),
                agente.passo() >= Nex.ULTIMO_PASSO ? null : SubidaDeNex.proximo(agente),
                !personagem.getAnteriores().isEmpty(), agente.recursos().morte().dtDoSocorro(),
                agente.recursos().loucura().dtDoSocorro(), agente.nexLiberadoAte());
    }

    static AgenteNaListaDto naLista(PersonagemOp personagem, Livro livro) {
        Agente agente = personagem.getFicha();
        return new AgenteNaListaDto(personagem.getId(), personagem.getNome(), agente.conceito(), agente.classe(),
                agente.classe().nome(), livro.origem(agente.origem()).map(OrigemDoAgente::nome).orElse(null),
                Nex.porcento(agente.passo()));
    }

    private static List<HabilidadeDto> habilidades(Agente agente, Livro livro) {
        List<HabilidadeDto> lista = new ArrayList<>();
        lista.add(new HabilidadeDto(agente.classe().nome(), HabilidadeDaClasse.nome(agente.classe()), null,
                CatalogoPronto.UNICO.descricaoDaHabilidade(agente.classe(), agente.passo()), true));
        livro.origem(agente.origem()).filter(o -> o.poder() != null)
                .ifPresent(o -> lista.add(new HabilidadeDto("Origem", o.poder().nome(), null, o.poder().descricao(), doSistema(o.codigo()))));
        trilha(agente.trilha(), livro).ifPresent(t -> t.ate(agente.passo())
                .forEach(h -> lista.add(new HabilidadeDto("Trilha", h.nome(), h.custo(), h.descricao(), doSistema(t.codigo())))));
        trilha(agente.trilhaVersatil(), livro).ifPresent(t -> t.ate(Nex.passo(10))
                .forEach(h -> lista.add(new HabilidadeDto("Versatilidade", h.nome(), h.custo(), h.descricao(), doSistema(t.codigo())))));
        for (Agente.PoderEscolhido escolhido : agente.poderes()) {
            // O Transcender já aparece pelo poder paranormal que trouxe
            livro.poder(escolhido.codigo()).filter(p -> !p.codigo().equals(Poder.TRANSCENDER)).ifPresent(p ->
                    lista.add(new HabilidadeDto(p.tipo() == Poder.Tipo.PARANORMAL ? "Poder paranormal" : "Poder",
                            escolhido.escolha() == null ? p.nome() : p.nome() + " (" + nomeDaEscolha(escolhido.escolha(), livro) + ")",
                            p.custo(), p.descricao(), doSistema(p.codigo()))));
        }
        return lista;
    }

    /** O que não foi criado por alguém: se está sem descrição, ela se lê no livro. */
    private static boolean doSistema(String codigo) {
        return !codigo.startsWith(CodigoProprio.PREFIXO);
    }

    /** A escolha guarda o elemento ou o código do ritual. */
    private static String nomeDaEscolha(String escolha, Livro livro) {
        return java.util.Arrays.stream(br.com.flyrpg.regras.op.Elemento.values()).filter(e -> e.name().equals(escolha))
                .map(br.com.flyrpg.regras.op.Elemento::nome).findFirst()
                .or(() -> livro.ritual(escolha).map(br.com.flyrpg.regras.op.Ritual::nome)).orElse(escolha);
    }

    private static ItemNaFichaDto item(Agente.ItemNaMochila item, Livro livro) {
        Optional<ItemDoAgente> doCatalogo = item.codigo() == null ? Optional.empty() : livro.item(item.codigo());
        Optional<ArmaDoAgente> arma = item.codigo() == null ? Optional.empty() : livro.arma(item.codigo());
        return new ItemNaFichaDto(item, arma.isPresent() ? "ARMA" : doCatalogo.map(i -> i.tipo().name()).orElse(null),
                doCatalogo.map(ItemDoAgente::descricao).orElse(null), arma.orElse(null),
                doCatalogo.filter(ItemDoAgente::ajudaNumaPericia).isPresent());
    }

    private static Optional<Trilha> trilha(String codigo, Livro livro) {
        return codigo == null ? Optional.empty() : livro.trilha(codigo);
    }
}
