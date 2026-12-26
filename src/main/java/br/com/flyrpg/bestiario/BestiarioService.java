package br.com.flyrpg.bestiario;

import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.bestiario.dto.PedidoDeMonstro;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Os monstros liberados em cada campanha e os que o mestre criou em qualquer lugar. Só ele vê e mexe. */
@Service
public class BestiarioService {

    private static final long NINGUEM = 0;

    private final ConteudoService conteudos;
    private final CampanhaService campanhas;

    public BestiarioService(ConteudoService conteudos, CampanhaService campanhas) {
        this.conteudos = conteudos;
        this.campanhas = campanhas;
    }

    /** Os 334 do SRD, públicos. */
    @Transactional(readOnly = true)
    public List<MonstroDto> doSrd() {
        return conteudos.doSrd(TipoDeConteudo.MONSTRO).stream().map(this::mostrar).toList();
    }

    @Transactional(readOnly = true)
    public List<MonstroDto> listar(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        return conteudos.naMaoDoMestre(campanhaId, usuarioId, TipoDeConteudo.MONSTRO).stream()
                .map(c -> mostrar(c, usuarioId)).toList();
    }

    @Transactional
    public MonstroDto criar(long campanhaId, long usuarioId, PedidoDeMonstro pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        Conteudo conteudo = conteudos.guardar(usuarioId, TipoDeConteudo.MONSTRO, pedido.paraConteudo());
        conteudos.liberarAprovado(conteudo, campanhaId);
        return mostrar(conteudo, usuarioId);
    }

    @Transactional
    public MonstroDto editar(long campanhaId, long monstroId, long usuarioId, PedidoDeMonstro pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        daMesa(campanhaId, usuarioId, monstroId);
        return mostrar(conteudos.reescrever(monstroId, usuarioId, pedido.paraConteudo()), usuarioId);
    }

    @Transactional
    public void apagar(long campanhaId, long monstroId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        daMesa(campanhaId, usuarioId, monstroId);
        conteudos.apagar(monstroId, usuarioId);
    }

    /** Um monstro do SRD (por código) ou da campanha (por id), para quem monta encontros. Quem chama confere o mestre. */
    @Transactional(readOnly = true)
    public MonstroDto monstro(long campanhaId, long mestreId, String codigo, Long id) {
        if (codigo != null) {
            return doSrd(codigo);
        }
        if (id == null) {
            throw new RegraVioladaException(List.of("Diga o código do monstro do SRD ou o id de um monstro da campanha"));
        }
        return mostrar(daMesa(campanhaId, mestreId, id));
    }

    /** O monstro de um encontro já salvo: continua valendo mesmo se foi apagado ou saiu da campanha. */
    @Transactional(readOnly = true)
    public MonstroDto monstroEmUso(String codigo, Long id) {
        return codigo != null ? doSrd(codigo) : monstroEmUso(id);
    }

    /** @param conteudoId um id guardado no banco (num combate, por exemplo), nunca vindo de um pedido */
    @Transactional(readOnly = true)
    public MonstroDto monstroEmUso(long conteudoId) {
        return conteudos.emUso(conteudoId).map(this::mostrar)
                .orElseThrow(() -> new NaoEncontradoException("Monstro não encontrado"));
    }

    private MonstroDto doSrd(String codigo) {
        return conteudos.doSrd(TipoDeConteudo.MONSTRO, codigo).map(this::mostrar)
                .orElseThrow(() -> new NaoEncontradoException("Monstro do SRD não encontrado: " + codigo));
    }

    private Conteudo daMesa(long campanhaId, long mestreId, long monstroId) {
        return conteudos.naMaoDoMestre(campanhaId, mestreId, TipoDeConteudo.MONSTRO, monstroId)
                .orElseThrow(() -> new NaoEncontradoException("Monstro não encontrado"));
    }

    private MonstroDto mostrar(Conteudo conteudo) {
        return mostrar(conteudo, NINGUEM);
    }

    private MonstroDto mostrar(Conteudo conteudo, long quemVe) {
        return MonstroDto.de(conteudo, conteudos.paraRegra(conteudo, Monstro.class), quemVe);
    }
}
