package br.com.flyrpg.op;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.dnd5e.CodigoProprio;
import br.com.flyrpg.regras.op.Agente;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;

/** O livro de cada pessoa: o que já vem no FlyRPG, o que ela criou e o que aprovaram nas campanhas dela. */
@Service
public class Estante {

    /** O que uma ficha cita. As ameaças ficam de fora: são do mestre. */
    static final List<TipoDeConteudo> DA_FICHA = List.of(TipoDeConteudo.ORIGEM, TipoDeConteudo.PODER, TipoDeConteudo.TRILHA,
            TipoDeConteudo.RITUAL, TipoDeConteudo.ARMA, TipoDeConteudo.EQUIPAMENTO);

    private final ConteudoService conteudos;

    public Estante(ConteudoService conteudos) {
        this.conteudos = conteudos;
    }

    /** O que esta pessoa pode escolher. */
    public LivroDoPortal para(long usuarioId) {
        return comProprios(conteudos.visiveis(DA_FICHA, usuarioId), null);
    }

    /** O que ela pode escolher para uma ficha que já existe, sem esquecer o que a ficha usa. */
    public LivroDoPortal para(long usuarioId, PersonagemOp personagem) {
        LivroDoPortal usa = emUso(personagem);
        return comProprios(conteudos.visiveis(DA_FICHA, usuarioId), usa instanceof LivroComProprios proprios ? proprios : null);
    }

    /** O que uma ficha já usa, mesmo que quem criou tenha apagado. */
    public LivroDoPortal emUso(PersonagemOp personagem) {
        return comProprios(proprios(personagem), null);
    }

    /** O conteúdo próprio que a ficha cita, agora ou num NEX que ainda dá para desfazer. */
    List<Conteudo> proprios(PersonagemOp personagem) {
        List<Agente> fichas = new ArrayList<>(personagem.getAnteriores());
        fichas.add(personagem.getFicha());
        Set<String> codigos = fichas.stream().flatMap(Estante::citados).filter(Objects::nonNull)
                .filter(c -> c.startsWith(CodigoProprio.PREFIXO)).collect(Collectors.toSet());
        return conteudos.emUso(DA_FICHA, codigos);
    }

    static Stream<String> citados(Agente a) {
        return Stream.of(Stream.of(a.origem(), a.trilha(), a.trilhaVersatil()), a.rituais().stream(),
                a.poderes().stream().map(Agente.PoderEscolhido::codigo),
                a.itens().stream().map(Agente.ItemNaMochila::codigo)).flatMap(s -> s);
    }

    private LivroDoPortal comProprios(Collection<Conteudo> proprios, LivroComProprios jaUsa) {
        return proprios.isEmpty() && jaUsa == null ? CatalogoPronto.UNICO
                : new LivroComProprios(List.copyOf(proprios), jaUsa, conteudos);
    }
}
