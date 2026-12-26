package br.com.flyrpg.conteudo;

import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.CodigoProprio;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Magia;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O conteúdo do SRD e o que cada pessoa cria. Quem não pode ver recebe 404, como se não existisse. */
@Service
public class ConteudoService {

    private final ConteudoRepository conteudos;
    private final LiberacaoRepository liberacoes;
    private final ConversorDeDados conversor;
    private final Map<TipoDeConteudo, FormatoDeConteudo> formatos;
    private final ApplicationEventPublisher eventos;

    public ConteudoService(ConteudoRepository conteudos, LiberacaoRepository liberacoes, ConversorDeDados conversor,
                           List<FormatoDeConteudo> formatos, ApplicationEventPublisher eventos) {
        this.conteudos = conteudos;
        this.liberacoes = liberacoes;
        this.conversor = conversor;
        this.eventos = eventos;
        this.formatos = formatos.stream().collect(Collectors.toMap(FormatoDeConteudo::tipo, Function.identity()));
    }

    /** O SRD, o que é da pessoa e o que foi aprovado nas campanhas dela, na mesma lista. */
    @Transactional(readOnly = true)
    public List<ConteudoDto> listar(long usuarioId, TipoDeConteudo tipo) {
        return conteudos.visiveis(tipo, usuarioId).stream().map(c -> mostrar(c, usuarioId)).toList();
    }

    @Transactional(readOnly = true)
    public ConteudoDto ver(long id, long usuarioId) {
        return mostrar(visivel(id, usuarioId), usuarioId);
    }

    @Transactional
    public ConteudoDto criar(long usuarioId, TipoDeConteudo tipo, PedidoDeConteudo pedido) {
        return mostrar(guardar(usuarioId, tipo, pedido), usuarioId);
    }

    @Transactional
    public ConteudoDto editar(long id, long usuarioId, PedidoDeConteudo pedido) {
        return mostrar(reescrever(id, usuarioId, pedido), usuarioId);
    }

    /** Some das listas, mas continua no banco: quem já usa não perde nada. */
    @Transactional
    public void apagar(long id, long usuarioId) {
        doDono(id, usuarioId).apagar();
    }

    // ---------- Para os outros módulos ----------

    @Transactional
    public Conteudo guardar(long usuarioId, TipoDeConteudo tipo, PedidoDeConteudo pedido) {
        Map<String, Object> dados = formato(tipo).conferir(pedido.nome(), pedido.dados());
        conferir(tipo, pedido.efeitos());
        conferirMagias(formato(tipo).magiasCitadas(dados), Set.of(), usuarioId);
        return conteudos.save(new Conteudo(usuarioId, tipo, codigoLivre(tipo, pedido.nome()), pedido.nome(),
                pedido.fonte(), dados, pedido.efeitos()));
    }

    @Transactional
    public Conteudo reescrever(long id, long usuarioId, PedidoDeConteudo pedido) {
        Conteudo conteudo = doDono(id, usuarioId);
        Map<String, Object> dados = formato(conteudo.getTipo()).conferir(pedido.nome(), pedido.dados());
        conferir(conteudo.getTipo(), pedido.efeitos());
        FormatoDeConteudo formato = formato(conteudo.getTipo());
        conferirMagias(formato.magiasCitadas(dados), formato.magiasCitadas(conteudo.getDados()), usuarioId);
        conteudo.reescrever(pedido.nome(), pedido.fonte(), dados, pedido.efeitos());
        // O mestre de cada campanha onde ele está fica sabendo
        liberacoes.findByConteudoId(id).forEach(l -> eventos.publishEvent(new EventoDaMesa(l.getCampanhaId(), "conteudo", true, null)));
        return conteudo;
    }

    /** O mestre pôs direto na campanha dele: já nasce aprovado. Quem chama confere que é o mestre. */
    @Transactional
    public void liberarAprovado(Conteudo conteudo, long campanhaId) {
        liberacoes.save(new Liberacao(conteudo.getId(), campanhaId).aprovar(conteudo));
    }

    /** O que foi aprovado na campanha e o que é do próprio mestre. Quem chama confere que é o mestre. */
    @Transactional(readOnly = true)
    public List<Conteudo> naMaoDoMestre(long campanhaId, long mestreId, TipoDeConteudo tipo) {
        return conteudos.naMaoDoMestre(campanhaId, mestreId, tipo);
    }

    @Transactional(readOnly = true)
    public Optional<Conteudo> naMaoDoMestre(long campanhaId, long mestreId, TipoDeConteudo tipo, long id) {
        return conteudos.naMaoDoMestre(campanhaId, mestreId, tipo, id);
    }

    /**
     * O que alguém já usa (um encontro salvo, por exemplo), mesmo apagado ou fora da campanha.
     * Só para ids que vieram do banco, nunca de um pedido.
     */
    @Transactional(readOnly = true)
    public Optional<Conteudo> emUso(long id) {
        return conteudos.findById(id);
    }

    /** O mesmo que {@link #emUso(long)}, pelos códigos guardados nos personagens. */
    @Transactional(readOnly = true)
    public List<Conteudo> emUso(TipoDeConteudo tipo, Collection<String> codigos) {
        return codigos.isEmpty() ? List.of() : conteudos.findByTipoAndCodigoIn(tipo, codigos);
    }

    @Transactional(readOnly = true)
    public List<Conteudo> emUso(Collection<TipoDeConteudo> tipos, Collection<String> codigos) {
        return codigos.isEmpty() ? List.of() : conteudos.findByTipoInAndCodigoIn(tipos, codigos);
    }

    /** Tudo destes tipos que a pessoa pode ver, sem o que já vem no FlyRPG quando isso fica em arquivos. */
    @Transactional(readOnly = true)
    public List<Conteudo> visiveis(Collection<TipoDeConteudo> tipos, long usuarioId) {
        return conteudos.visiveis(tipos, usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Conteudo> doSrd(TipoDeConteudo tipo) {
        return conteudos.doSrd(tipo);
    }

    @Transactional(readOnly = true)
    public Optional<Conteudo> doSrd(TipoDeConteudo tipo, String codigo) {
        return conteudos.doSrd(tipo, codigo);
    }

    /** Um item do SRD ou criado por alguém, se esta pessoa pode ver. */
    @Transactional(readOnly = true)
    public Optional<Item> item(String codigo, long usuarioId) {
        return conteudos.visivelPorCodigo(TipoDeConteudo.ITEM, codigo, usuarioId).map(c -> paraRegra(c, Item.class));
    }

    @Transactional(readOnly = true)
    public Optional<Conteudo> visivel(TipoDeConteudo tipo, String codigo, long usuarioId) {
        return conteudos.visivelPorCodigo(tipo, codigo, usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Magia> magiasVisiveis(long usuarioId) {
        return conteudos.visiveis(TipoDeConteudo.MAGIA, usuarioId).stream().map(c -> paraRegra(c, Magia.class)).toList();
    }

    /**
     * As magias destes códigos: as que a pessoa pode ver e as que o personagem já sabe,
     * que continuam valendo mesmo apagadas ou fora da campanha.
     *
     * @param jaSabe códigos que vieram do banco, nunca de um pedido
     */
    @Transactional(readOnly = true)
    public Map<String, Magia> magias(Collection<String> pedidas, Collection<String> jaSabe, long usuarioId) {
        Map<String, Magia> achadas = new HashMap<>(magiasEmUso(jaSabe));
        List<String> novas = pedidas.stream().filter(codigo -> !jaSabe.contains(codigo)).toList();
        if (!novas.isEmpty()) {
            achadas.putAll(porCodigo(conteudos.visiveisPorCodigo(TipoDeConteudo.MAGIA, novas, usuarioId)));
        }
        return achadas;
    }

    /** As magias que o personagem já tem, pelo código. */
    @Transactional(readOnly = true)
    public Map<String, Magia> magiasEmUso(Collection<String> jaSabe) {
        return porCodigo(emUso(TipoDeConteudo.MAGIA, jaSabe));
    }

    private Map<String, Magia> porCodigo(List<Conteudo> magias) {
        return magias.stream().collect(Collectors.toMap(Conteudo::getCodigo, c -> paraRegra(c, Magia.class)));
    }

    /** As magias que uma raça, subclasse ou item dá, pelos códigos. */
    public Set<String> magiasCitadas(Conteudo conteudo) {
        FormatoDeConteudo formato = formatos.get(conteudo.getTipo());
        return formato == null ? Set.of() : formato.magiasCitadas(conteudo.getDados());
    }

    public <T> T paraRegra(Conteudo conteudo, Class<T> classe) {
        return conversor.paraRegra(conteudo.getCodigo(), conteudo.getNome(), conteudo.getDados(), classe);
    }

    // ---------- Por dentro ----------

    private Conteudo visivel(long id, long usuarioId) {
        return conteudos.visivel(id, usuarioId).orElseThrow(() -> new NaoEncontradoException("Conteúdo não encontrado"));
    }

    Conteudo doDono(long id, long usuarioId) {
        Conteudo conteudo = visivel(id, usuarioId);
        if (!conteudo.ehDe(usuarioId)) {
            throw new ProibidoException("Só quem criou pode mudar. Duplique para fazer a sua versão");
        }
        return conteudo;
    }

    FormatoDeConteudo formato(TipoDeConteudo tipo) {
        FormatoDeConteudo formato = formatos.get(tipo);
        if (formato == null) {
            throw new RegraVioladaException(List.of("Ainda não dá para criar conteúdo do tipo " + tipo));
        }
        return formato;
    }

    private void conferirMagias(Set<String> citadas, Set<String> jaCitava, long usuarioId) {
        List<String> novas = citadas.stream().filter(m -> !jaCitava.contains(m)).toList();
        if (novas.isEmpty()) {
            return;
        }
        Set<String> visiveis = conteudos.visiveisPorCodigo(TipoDeConteudo.MAGIA, novas, usuarioId).stream()
                .map(Conteudo::getCodigo).collect(Collectors.toSet());
        List<String> erros = novas.stream().filter(m -> !visiveis.contains(m)).map(m -> "Magia não existe: " + m).toList();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
    }

    private static void conferir(TipoDeConteudo tipo, List<Efeito> efeitos) {
        if (tipo.sistema() != Sistema.DND_5E && !efeitos.isEmpty()) {
            throw new RegraVioladaException(List.of("Aqui os efeitos vão dentro de \"dados\""));
        }
        List<String> erros = efeitos.stream().flatMap(e -> e.erros().stream()).distinct().toList();
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
    }

    /** O código sai do nome. Se já tem dono, ganha um final sorteado, que não conta nada sobre os outros. */
    private String codigoLivre(TipoDeConteudo tipo, String nome) {
        // No OP o tipo entra no código: uma ficha cita arma e item no mesmo lugar, e eles não podem se confundir
        String codigo = CodigoProprio.de(tipo.sistema() == Sistema.DND_5E ? nome : tipo.name() + " " + nome);
        return conteudos.existsByTipoAndCodigo(tipo, codigo)
                ? codigo + "-" + UUID.randomUUID().toString().substring(0, 8) : codigo;
    }

    public ConteudoDto mostrar(Conteudo c, long usuarioId) {
        FormatoDeConteudo formato = formatos.get(c.getTipo());
        ConteudoDto.DeOnde deOnde = c.getOrigem() == Origem.SRD ? ConteudoDto.DeOnde.SRD
                : c.ehDe(usuarioId) ? ConteudoDto.DeOnde.MEU : ConteudoDto.DeOnde.CAMPANHA;
        return new ConteudoDto(c.getId(), c.getTipo(), c.getCodigo(), c.getNome(), deOnde, c.getFonte(),
                formato == null ? c.getDados() : formato.mostrar(c.getDados()), c.getEfeitos());
    }
}
