package br.com.flyrpg.personagem;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.Caracteristica;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** A raça e o antecedente do personagem: os do SRD estão no código; os que alguém criou, na tabela conteudo. */
@Component
public class OrigemDoPersonagem {

    private final ConteudoService conteudos;

    public OrigemDoPersonagem(ConteudoService conteudos) {
        this.conteudos = conteudos;
    }

    /** A que ele usa, mesmo se quem criou apagou ou tirou da campanha. */
    public Raca raca(PersonagemDnd5e personagem) {
        return Racas.porCodigo(personagem.getCodigoDaRaca())
                .orElseGet(() -> regra(emUso(TipoDeConteudo.RACA, personagem.getCodigoDaRaca()), Raca.class));
    }

    public Antecedente antecedente(PersonagemDnd5e personagem) {
        return Antecedentes.porCodigo(personagem.getCodigoDoAntecedente()).orElseGet(
                () -> regra(emUso(TipoDeConteudo.ANTECEDENTE, personagem.getCodigoDoAntecedente()), Antecedente.class));
    }

    /** Uma raça que esta pessoa pode escolher. */
    public Optional<Raca> racaVisivel(String codigo, long usuarioId) {
        return Racas.porCodigo(codigo).or(() -> visivel(TipoDeConteudo.RACA, codigo, usuarioId, Raca.class));
    }

    public Optional<Antecedente> antecedenteVisivel(String codigo, long usuarioId) {
        return Antecedentes.porCodigo(codigo)
                .or(() -> visivel(TipoDeConteudo.ANTECEDENTE, codigo, usuarioId, Antecedente.class));
    }

    /** O que a raça que alguém criou faz na ficha. */
    public Optional<Caracteristica> daRaca(PersonagemDnd5e personagem) {
        if (Racas.porCodigo(personagem.getCodigoDaRaca()).isPresent()) {
            return Optional.empty();
        }
        Conteudo conteudo = emUso(TipoDeConteudo.RACA, personagem.getCodigoDaRaca());
        return regra(conteudo, Raca.class).caracteristica(conteudo.getEfeitos());
    }

    public Optional<Caracteristica> doAntecedente(PersonagemDnd5e personagem) {
        if (Antecedentes.porCodigo(personagem.getCodigoDoAntecedente()).isPresent()) {
            return Optional.empty();
        }
        Conteudo conteudo = emUso(TipoDeConteudo.ANTECEDENTE, personagem.getCodigoDoAntecedente());
        return regra(conteudo, Antecedente.class).caracteristica(conteudo.getEfeitos());
    }

    /** O mesmo, para quem ainda está escolhendo. */
    public Optional<Caracteristica> daRacaVisivel(String codigo, long usuarioId) {
        return codigo == null || Racas.porCodigo(codigo).isPresent() ? Optional.empty()
                : conteudos.visivel(TipoDeConteudo.RACA, codigo, usuarioId)
                        .flatMap(c -> regra(c, Raca.class).caracteristica(c.getEfeitos()));
    }

    public Optional<Caracteristica> doAntecedenteVisivel(String codigo, long usuarioId) {
        return codigo == null || Antecedentes.porCodigo(codigo).isPresent() ? Optional.empty()
                : conteudos.visivel(TipoDeConteudo.ANTECEDENTE, codigo, usuarioId)
                        .flatMap(c -> regra(c, Antecedente.class).caracteristica(c.getEfeitos()));
    }

    private Conteudo emUso(TipoDeConteudo tipo, String codigo) {
        return conteudos.emUso(tipo, List.of(codigo)).stream().findFirst()
                .orElseThrow(() -> new IllegalStateException(tipo + " sumiu do banco: " + codigo));
    }

    private <T> T regra(Conteudo conteudo, Class<T> classe) {
        return conteudos.paraRegra(conteudo, classe);
    }

    private <T> Optional<T> visivel(TipoDeConteudo tipo, String codigo, long usuarioId, Class<T> classe) {
        return codigo == null ? Optional.empty()
                : conteudos.visivel(tipo, codigo, usuarioId).map(c -> conteudos.paraRegra(c, classe));
    }
}
