package br.com.flyrpg.encontro;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.encontro.dto.EncontroDto;
import br.com.flyrpg.encontro.dto.EncontroDto.CriaturaDto;
import br.com.flyrpg.encontro.dto.PedidoDeEncontro;
import br.com.flyrpg.encontro.dto.PedidoDeEncontro.PedidoDeCriatura;
import br.com.flyrpg.encontro.Inimigos.Inimigo;
import br.com.flyrpg.sistema.PorSistema;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Os encontros do mestre e a dificuldade deles para o grupo da mesa. */
@Service
public class EncontroService {

    private final EncontroRepository encontros;
    private final CampanhaService campanhas;
    private final PorSistema<Inimigos> inimigos;

    public EncontroService(EncontroRepository encontros, CampanhaService campanhas, List<Inimigos> inimigos) {
        this.encontros = encontros;
        this.campanhas = campanhas;
        this.inimigos = new PorSistema<>(inimigos);
    }

    @Transactional(readOnly = true)
    public List<EncontroDto> listar(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        return encontros.findByCampanhaIdOrderByIdDesc(campanhaId).stream().map(this::mostrar).toList();
    }

    @Transactional
    public EncontroDto criar(long campanhaId, long usuarioId, PedidoDeEncontro pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        List<Criatura> criaturas = conferir(campanhaId, usuarioId, pedido.criaturas(), List.of());
        return mostrar(encontros.save(new Encontro(campanhaId, pedido.nome(), criaturas)));
    }

    @Transactional
    public EncontroDto editar(long campanhaId, long encontroId, long usuarioId, PedidoDeEncontro pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Encontro encontro = daCampanha(campanhaId, encontroId);
        List<Criatura> criaturas = conferir(campanhaId, usuarioId, pedido.criaturas(), encontro.getCriaturas());
        encontro.reescrever(pedido.nome(), criaturas);
        return mostrar(encontro);
    }

    @Transactional
    public void apagar(long campanhaId, long encontroId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        encontros.delete(daCampanha(campanhaId, encontroId));
    }

    /** Mede um encontro ainda não salvo, para a tela mostrar a dificuldade enquanto o mestre monta. */
    @Transactional(readOnly = true)
    public EncontroDto avaliar(long campanhaId, long usuarioId, List<PedidoDeCriatura> pedidas) {
        campanhas.doMestre(campanhaId, usuarioId);
        return montar(campanhaId, null, "", conferir(campanhaId, usuarioId, pedidas, List.of()));
    }

    /** As criaturas do encontro, uma por uma, para o rastreador de iniciativa. */
    @Transactional(readOnly = true)
    public List<Inimigo> inimigosDoEncontro(long campanhaId, long encontroId) {
        Inimigos daqui = daqui(campanhaId);
        return daCampanha(campanhaId, encontroId).getCriaturas().stream()
                .flatMap(c -> Collections.nCopies(c.getQuantidade(), daqui.emUso(c.getCodigoSrd(), c.getConteudoId())).stream())
                .toList();
    }

    /** Os inimigos do sistema desta campanha. */
    @Transactional(readOnly = true)
    public Inimigos daqui(long campanhaId) {
        return inimigos.de(campanhas.sistemaDa(campanhaId));
    }

    /** 404 se um monstro não existe ou não é da campanha, a não ser que já estivesse no encontro. */
    private List<Criatura> conferir(long campanhaId, long mestreId, List<PedidoDeCriatura> pedidas,
                                    List<Criatura> jaNoEncontro) {
        Inimigos daqui = daqui(campanhaId);
        return pedidas.stream().map(p -> {
            boolean jaEstava = p.codigo() == null && p.monstroId() != null
                    && jaNoEncontro.stream().anyMatch(c -> p.monstroId().equals(c.getConteudoId()));
            Inimigo inimigo = jaEstava ? daqui.emUso(null, p.monstroId())
                    : daqui.daMesa(campanhaId, mestreId, p.codigo(), p.monstroId());
            return inimigo.codigo() != null
                    ? new Criatura(inimigo.codigo(), null, p.quantidade())
                    : new Criatura(null, inimigo.conteudoId(), p.quantidade());
        }).toList();
    }

    private Encontro daCampanha(long campanhaId, long encontroId) {
        return encontros.findByIdAndCampanhaId(encontroId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Encontro não encontrado"));
    }

    private EncontroDto mostrar(Encontro encontro) {
        return montar(encontro.getCampanhaId(), encontro.getId(), encontro.getNome(), encontro.getCriaturas());
    }

    private EncontroDto montar(long campanhaId, Long id, String nome, List<Criatura> criaturas) {
        Inimigos daqui = daqui(campanhaId);
        List<CriaturaDto> linhas = criaturas.stream().map(c -> {
            Inimigo i = daqui.emUso(c.getCodigoSrd(), c.getConteudoId());
            return new CriaturaDto(c.getCodigoSrd(), c.getConteudoId(), i.nome(), i.desafio(), i.xp(), c.getQuantidade());
        }).toList();
        int xpTotal = linhas.stream().mapToInt(l -> l.xp() * l.quantidade()).sum();
        return new EncontroDto(id, nome, linhas, xpTotal, daqui.avaliar(campanhas.personagensDaMesa(campanhaId), xpTotal));
    }
}
