package br.com.flyrpg.campanha;

import br.com.flyrpg.campanha.dto.CampanhaDto;
import br.com.flyrpg.campanha.dto.ConviteDto;
import br.com.flyrpg.campanha.dto.PedidoDeCampanha;
import br.com.flyrpg.campanha.dto.ResumoDeCampanhaDto;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.comum.SaiuDaCampanha;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.conteudo.LiberacaoRepository;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.Personagens;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.retrato.Retrato;
import br.com.flyrpg.retrato.RetratoService;
import br.com.flyrpg.sistema.SistemaDeRpg;
import br.com.flyrpg.sistema.Sistemas;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Criar, listar, editar e apagar campanhas, e dizer quem pode o quê em cada uma. */
@Service
public class CampanhaService {

    private final CampanhaRepository campanhas;
    private final MembroRepository membros;
    private final UsuarioRepository usuarios;
    private final Personagens personagens;
    private final Sistemas sistemas;
    private final RetratoService retratos;
    private final LiberacaoRepository liberacoes;
    private final ApplicationEventPublisher eventos;

    public CampanhaService(CampanhaRepository campanhas, MembroRepository membros, UsuarioRepository usuarios,
                           Personagens personagens, Sistemas sistemas, RetratoService retratos,
                           LiberacaoRepository liberacoes,
                           ApplicationEventPublisher eventos) {
        this.eventos = eventos;
        this.personagens = personagens;
        this.sistemas = sistemas;
        this.retratos = retratos;
        this.liberacoes = liberacoes;
        this.campanhas = campanhas;
        this.membros = membros;
        this.usuarios = usuarios;
    }

    /** Quem cria a campanha é o mestre dela. */
    @Transactional
    public CampanhaDto criar(long usuarioId, PedidoDeCampanha pedido) {
        Campanha campanha = campanhas.save(new Campanha(pedido.sistema(), pedido.nome(), pedido.descricao()));
        membros.save(new Membro(campanha.getId(), usuarioId, Papel.MESTRE, null));
        return mostrar(campanha, membroDe(campanha.getId(), usuarioId));
    }

    @Transactional(readOnly = true)
    public List<ResumoDeCampanhaDto> minhas(long usuarioId) {
        Map<Long, Membro> euPorCampanha = membros.findByUsuarioId(usuarioId).stream()
                .collect(Collectors.toMap(Membro::getCampanhaId, Function.identity()));
        Map<Long, List<Membro>> todos = membros.findByCampanhaIdIn(euPorCampanha.keySet()).stream()
                .collect(Collectors.groupingBy(Membro::getCampanhaId));
        Map<Long, String> nomes = nomesDe(todos.values().stream().flatMap(List::stream).toList());

        return campanhas.findAllById(euPorCampanha.keySet()).stream()
                .sorted(Comparator.comparing(Campanha::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(campanha -> {
                    List<Membro> daCampanha = todos.get(campanha.getId());
                    String mestre = daCampanha.stream().filter(Membro::ehMestre)
                            .map(m -> nomes.get(m.getUsuarioId())).findFirst().orElse("");
                    int jogadores = (int) daCampanha.stream().filter(m -> !m.ehMestre()).count();
                    return new ResumoDeCampanhaDto(campanha.getId(), campanha.getNome(), campanha.getSistema(),
                            euPorCampanha.get(campanha.getId()).getPapel(), mestre, jogadores);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public CampanhaDto ver(long campanhaId, long usuarioId) {
        Membro eu = membroDe(campanhaId, usuarioId);
        return mostrar(campanhas.findById(campanhaId).orElseThrow(), eu);
    }

    @Transactional
    public CampanhaDto editar(long campanhaId, long usuarioId, PedidoDeCampanha pedido) {
        Membro eu = doMestre(campanhaId, usuarioId);
        Campanha campanha = campanhas.findById(campanhaId).orElseThrow();
        campanha.editar(pedido.nome(), pedido.descricao());
        return mostrar(campanha, eu);
    }

    @Transactional
    public void apagar(long campanhaId, long usuarioId) {
        doMestre(campanhaId, usuarioId);
        // O banco apaga junto os membros e tudo que é da campanha
        campanhas.deleteById(campanhaId);
        eventos.publishEvent(new SaiuDaCampanha(campanhaId, null));
    }

    @Transactional
    public CampanhaDto trocarCodigoDeConvite(long campanhaId, long usuarioId) {
        Membro eu = doMestre(campanhaId, usuarioId);
        Campanha campanha = campanhas.findById(campanhaId).orElseThrow();
        campanha.trocarCodigoDeConvite();
        return mostrar(campanha, eu);
    }

    @Transactional(readOnly = true)
    public ConviteDto verConvite(String codigo, long usuarioId) {
        Campanha campanha = comConvite(codigo);
        List<Membro> daCampanha = membros.findByCampanhaIdOrderByIdAsc(campanha.getId());
        Map<Long, String> nomes = nomesDe(daCampanha);
        String mestre = daCampanha.stream().filter(Membro::ehMestre)
                .map(m -> nomes.get(m.getUsuarioId())).findFirst().orElse("");
        boolean jaParticipo = daCampanha.stream().anyMatch(m -> m.getUsuarioId() == usuarioId);
        return new ConviteDto(campanha.getId(), campanha.getNome(), mestre, campanha.getSistema(), jaParticipo);
    }

    /** Entrar como jogador. Quem já participa só recebe a campanha de volta. */
    @Transactional
    public CampanhaDto aceitarConvite(String codigo, long usuarioId, Long personagemId) {
        Campanha campanha = comConvite(codigo);
        Membro eu = membros.findByCampanhaIdAndUsuarioId(campanha.getId(), usuarioId).orElseGet(() -> {
            conferirPersonagem(campanha, usuarioId, personagemId);
            return membros.save(new Membro(campanha.getId(), usuarioId, Papel.JOGADOR, personagemId));
        });
        return mostrar(campanha, eu);
    }

    @Transactional
    public CampanhaDto escolherPersonagem(long campanhaId, long usuarioId, Long personagemId) {
        Membro eu = membroDe(campanhaId, usuarioId);
        if (eu.ehMestre()) {
            throw new RegraVioladaException(List.of("O mestre não joga com personagem na própria campanha"));
        }
        Campanha campanha = campanhas.findById(campanhaId).orElseThrow();
        conferirPersonagem(campanha, usuarioId, personagemId);
        eu.jogarCom(personagemId);
        return mostrar(campanha, eu);
    }

    /**
     * O mestre tira um jogador; o jogador tira a si mesmo. O mestre não sai: apaga a campanha.
     * O que a pessoa liberou para a mesa sai junto com ela.
     */
    @Transactional
    public void remover(long campanhaId, long usuarioId, long membroId) {
        Membro eu = membroDe(campanhaId, usuarioId);
        Membro alvo = daCampanha(campanhaId, membroId);
        if (!eu.ehMestre() && !eu.getId().equals(alvo.getId())) {
            throw new ProibidoException("Só o mestre pode remover outra pessoa");
        }
        if (alvo.ehMestre()) {
            throw new RegraVioladaException(List.of("O mestre não sai da campanha: se quiser encerrar, apague a campanha"));
        }
        liberacoes.tirarOsDe(campanhaId, alvo.getUsuarioId());
        membros.delete(alvo);
        eventos.publishEvent(new SaiuDaCampanha(campanhaId, alvo.getUsuarioId()));
    }

    /**
     * A participação de quem pediu: 404 se a campanha não existe, 403 se não participa dela.
     * Os outros módulos (sessões, encontros, wiki...) passam por aqui antes de qualquer coisa.
     */
    @Transactional(readOnly = true)
    public Membro membroDe(long campanhaId, long usuarioId) {
        if (!campanhas.existsById(campanhaId)) {
            throw new NaoEncontradoException("Campanha não encontrada");
        }
        return membros.findByCampanhaIdAndUsuarioId(campanhaId, usuarioId)
                .orElseThrow(() -> new ProibidoException("Você não participa dessa campanha"));
    }

    /** Como o membroDe, mas só deixa passar o mestre. */
    @Transactional(readOnly = true)
    public Membro doMestre(long campanhaId, long usuarioId) {
        Membro eu = membroDe(campanhaId, usuarioId);
        if (!eu.ehMestre()) {
            throw new ProibidoException("Só o mestre da campanha pode fazer isso");
        }
        return eu;
    }

    /** Para o que só um sistema tem: na campanha de outro, não existe. */
    @Transactional(readOnly = true)
    public Membro membroDe(long campanhaId, long usuarioId, Sistema sistema) {
        return daMesmaRegra(membroDe(campanhaId, usuarioId), sistema);
    }

    @Transactional(readOnly = true)
    public Membro doMestre(long campanhaId, long usuarioId, Sistema sistema) {
        return daMesmaRegra(doMestre(campanhaId, usuarioId), sistema);
    }

    private Membro daMesmaRegra(Membro eu, Sistema sistema) {
        if (sistemaDa(eu.getCampanhaId()) != sistema) {
            throw new NaoEncontradoException("Isso não existe no sistema desta campanha");
        }
        return eu;
    }

    @Transactional(readOnly = true)
    public Sistema sistemaDa(long campanhaId) {
        return campanhas.findById(campanhaId).map(Campanha::getSistema)
                .orElseThrow(() -> new NaoEncontradoException("Campanha não encontrada"));
    }

    /** Para onde vai a rolagem feita pela ficha: a campanha mais recente em que o personagem está. */
    @Transactional(readOnly = true)
    public Optional<Long> campanhaDoPersonagem(long personagemId) {
        return membros.findFirstByPersonagemIdOrderByIdDesc(personagemId).map(Membro::getCampanhaId);
    }

    /** Quem participa da campanha (o mestre e os jogadores). */
    @Transactional(readOnly = true)
    public List<Membro> membrosDaMesa(long campanhaId) {
        return membros.findByCampanhaIdOrderByIdAsc(campanhaId);
    }

    /** Os personagens que estão na mesa. */
    @Transactional(readOnly = true)
    public List<Personagem> personagensDaMesa(long campanhaId) {
        List<Long> ids = membros.findByCampanhaIdOrderByIdAsc(campanhaId).stream()
                .map(Membro::getPersonagemId).filter(Objects::nonNull).toList();
        return personagens.porIds(ids);
    }

    /** Os mesmos, presos até o fim da transação, para mudar. */
    @Transactional
    public List<Personagem> personagensDaMesaParaMudar(long campanhaId) {
        return personagens.paraMudar(membros.findByCampanhaIdOrderByIdAsc(campanhaId).stream()
                .map(Membro::getPersonagemId).filter(Objects::nonNull).toList());
    }

    /** O personagem que esta pessoa pôs na mesa; vazio para o mestre e para quem ainda não escolheu. */
    @Transactional(readOnly = true)
    public Optional<Personagem> meuPersonagem(long campanhaId, long usuarioId) {
        Long id = membroDe(campanhaId, usuarioId).getPersonagemId();
        return id == null ? Optional.empty() : personagens.porIds(List.of(id)).stream().findFirst();
    }

    /** Para o que muda o personagem pela campanha: comprar, vender, guardar e pegar do baú. */
    @Transactional
    public Personagem meuPersonagemParaMudar(long campanhaId, long usuarioId) {
        Long id = membroDe(campanhaId, usuarioId).getPersonagemId();
        return personagens.paraMudar(id == null ? List.of() : List.of(id)).stream().findFirst()
                .orElseThrow(() -> new RegraVioladaException(List.of("Escolha primeiro o seu personagem nesta campanha")));
    }

    private Campanha comConvite(String codigo) {
        return campanhas.findByCodigoDeConvite(CodigoDeConvite.arrumar(codigo))
                .orElseThrow(() -> new NaoEncontradoException("Convite não encontrado: peça um novo ao mestre"));
    }

    /** O personagem precisa ser de quem está entrando e do mesmo sistema da campanha. */
    private void conferirPersonagem(Campanha campanha, long usuarioId, Long personagemId) {
        if (personagemId == null) {
            return;
        }
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        if (personagem.getSistema() != campanha.getSistema()) {
            throw new RegraVioladaException(List.of("Esse personagem é de outro sistema de RPG"));
        }
    }

    private CampanhaDto mostrar(Campanha campanha, Membro eu) {
        List<Membro> daCampanha = membros.findByCampanhaIdOrderByIdAsc(campanha.getId());
        Map<Long, String> nomes = nomesDe(daCampanha);
        Map<Long, Personagem> naMesa = personagens.porIds(daCampanha.stream()
                        .map(Membro::getPersonagemId).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(Personagem::getId, Function.identity()));
        Set<Long> comRetrato = retratos.quaisTem(naMesa.keySet());
        List<CampanhaDto.MembroDto> lista = daCampanha.stream()
                .sorted(Comparator.comparing(Membro::getPapel))
                .map(m -> new CampanhaDto.MembroDto(m.getId(), nomes.get(m.getUsuarioId()), m.getPapel(),
                        m.getUsuarioId() == eu.getUsuarioId(), cartao(naMesa.get(m.getPersonagemId()), eu, comRetrato)))
                .toList();
        return new CampanhaDto(campanha.getId(), campanha.getNome(), campanha.getDescricao(), campanha.getSistema(),
                eu.getPapel(), eu.ehMestre() ? campanha.getCodigoDeConvite() : null, lista);
    }

    /** O PV exato é do mestre e do dono do personagem; os outros só veem a faixa. */
    private CampanhaDto.PersonagemNaMesaDto cartao(Personagem personagem, Membro eu, Set<Long> comRetrato) {
        if (personagem == null) {
            return null;
        }
        SistemaDeRpg sistema = sistemas.de(personagem);
        SistemaDeRpg.Resumo resumo = sistema.resumo(personagem);
        SistemaDeRpg.Vida vida = sistema.vida(personagem);
        boolean veOsNumeros = eu.ehMestre() || personagem.ehDe(eu.getUsuarioId());
        CampanhaDto.PvNaMesa pvNaMesa = new CampanhaDto.PvNaMesa(vida.faixa(),
                veOsNumeros ? vida.atual() : null,
                veOsNumeros ? vida.maximo() : null,
                veOsNumeros ? vida.temporarios() : null);

        return new CampanhaDto.PersonagemNaMesaDto(personagem.getId(), personagem.getNome(), resumo.origem(), resumo.classe(),
                resumo.codigoDaClasse(), resumo.nivel(), sistema.defesa(personagem), pvNaMesa,
                sistema.condicoes(personagem).stream().map(SistemaDeRpg.CondicaoMarcada::nome).toList(),
                comRetrato.contains(personagem.getId()));
    }

    /**
     * O retrato de quem está na mesa, para qualquer participante da campanha.
     * O retrato pelo caminho do personagem continua sendo só do dono.
     */
    @Transactional(readOnly = true)
    public Optional<Retrato> retratoNaMesa(long campanhaId, long usuarioId, long membroId) {
        membroDe(campanhaId, usuarioId);
        Membro alvo = daCampanha(campanhaId, membroId);
        return Optional.ofNullable(alvo.getPersonagemId()).flatMap(retratos::doPersonagem);
    }

    private Membro daCampanha(long campanhaId, long membroId) {
        return membros.findById(membroId)
                .filter(m -> m.getCampanhaId() == campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não está na campanha"));
    }

    private Map<Long, String> nomesDe(Collection<Membro> deQuem) {
        return usuarios.findAllById(deQuem.stream().map(Membro::getUsuarioId).distinct().toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
    }
}
