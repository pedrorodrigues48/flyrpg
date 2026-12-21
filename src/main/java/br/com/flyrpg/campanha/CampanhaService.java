package br.com.flyrpg.campanha;

import br.com.flyrpg.campanha.dto.CampanhaDto;
import br.com.flyrpg.campanha.dto.PedidoDeCampanha;
import br.com.flyrpg.campanha.dto.ResumoDeCampanhaDto;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Criar, listar, editar e apagar campanhas, e dizer quem pode o quê em cada uma. */
@Service
public class CampanhaService {

    private final CampanhaRepository campanhas;
    private final MembroRepository membros;
    private final UsuarioRepository usuarios;

    public CampanhaService(CampanhaRepository campanhas, MembroRepository membros, UsuarioRepository usuarios) {
        this.campanhas = campanhas;
        this.membros = membros;
        this.usuarios = usuarios;
    }

    /** Quem cria a campanha é o mestre dela. */
    @Transactional
    public CampanhaDto criar(long usuarioId, PedidoDeCampanha pedido) {
        Campanha campanha = campanhas.save(new Campanha(pedido.nome(), pedido.descricao()));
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

    private CampanhaDto mostrar(Campanha campanha, Membro eu) {
        List<Membro> daCampanha = membros.findByCampanhaIdOrderByIdAsc(campanha.getId());
        Map<Long, String> nomes = nomesDe(daCampanha);
        List<CampanhaDto.MembroDto> lista = daCampanha.stream()
                .sorted(Comparator.comparing(Membro::getPapel))
                .map(m -> new CampanhaDto.MembroDto(m.getId(), nomes.get(m.getUsuarioId()), m.getPapel(),
                        m.getUsuarioId() == eu.getUsuarioId()))
                .toList();
        return new CampanhaDto(campanha.getId(), campanha.getNome(), campanha.getDescricao(), campanha.getSistema(),
                eu.getPapel(), lista);
    }

    private Map<Long, String> nomesDe(Collection<Membro> deQuem) {
        return usuarios.findAllById(deQuem.stream().map(Membro::getUsuarioId).distinct().toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
    }
}
