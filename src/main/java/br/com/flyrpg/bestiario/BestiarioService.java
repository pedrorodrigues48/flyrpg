package br.com.flyrpg.bestiario;

import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.bestiario.dto.PedidoDeMonstro;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.NivelDeDesafio;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.srd.Monstros;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Os monstros próprios de cada campanha. Só o mestre vê e mexe. */
@Service
public class BestiarioService {

    private final MonstroProprioRepository monstros;
    private final CampanhaService campanhas;

    public BestiarioService(MonstroProprioRepository monstros, CampanhaService campanhas) {
        this.monstros = monstros;
        this.campanhas = campanhas;
    }

    @Transactional(readOnly = true)
    public List<MonstroDto> listar(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        return monstros.findByCampanhaIdOrderByNomeAsc(campanhaId).stream().map(BestiarioService::mostrar).toList();
    }

    @Transactional
    public MonstroDto criar(long campanhaId, long usuarioId, PedidoDeMonstro pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        conferir(pedido);
        return mostrar(monstros.save(new MonstroProprio(campanhaId, pedido)));
    }

    @Transactional
    public MonstroDto editar(long campanhaId, long monstroId, long usuarioId, PedidoDeMonstro pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        conferir(pedido);
        MonstroProprio monstro = daCampanha(campanhaId, monstroId);
        monstro.reescrever(pedido);
        return mostrar(monstro);
    }

    @Transactional
    public void apagar(long campanhaId, long monstroId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        monstros.delete(daCampanha(campanhaId, monstroId));
    }

    /** Um monstro do SRD (por código) ou da campanha (por id), para quem monta encontros. Sem checar o mestre. */
    @Transactional(readOnly = true)
    public MonstroDto monstro(long campanhaId, String codigo, Long id) {
        if (codigo != null) {
            return Monstros.porCodigo(codigo).map(MonstroDto::doSrd)
                    .orElseThrow(() -> new NaoEncontradoException("Monstro do SRD não encontrado: " + codigo));
        }
        if (id == null) {
            throw new RegraVioladaException(List.of("Diga o código do monstro do SRD ou o id de um monstro da campanha"));
        }
        return mostrar(daCampanha(campanhaId, id));
    }

    private static void conferir(PedidoDeMonstro pedido) {
        if (!NivelDeDesafio.valido(pedido.nd())) {
            throw new RegraVioladaException(List.of("Nível de desafio inválido: use 0, 1/8, 1/4, 1/2 ou de 1 a 30"));
        }
    }

    private MonstroProprio daCampanha(long campanhaId, long monstroId) {
        return monstros.findByIdAndCampanhaId(monstroId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Monstro não encontrado"));
    }

    private static MonstroDto mostrar(MonstroProprio m) {
        return new MonstroDto(null, m.getId(), true, m.getNome(), m.getTamanho(), m.getTipo(), m.getAlinhamento(),
                m.getClasseDeArmadura(), m.getPv(), m.getDadosDeVida(), m.getDeslocamento(),
                new Atributos(m.getForca(), m.getDestreza(), m.getConstituicao(), m.getInteligencia(),
                        m.getSabedoria(), m.getCarisma()),
                m.getNd(), NivelDeDesafio.xp(m.getNd()), m.getAcoes());
    }
}
