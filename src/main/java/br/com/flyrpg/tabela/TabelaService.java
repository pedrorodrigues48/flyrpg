package br.com.flyrpg.tabela;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.tabela.dto.PedidoDeTabela;
import br.com.flyrpg.tabela.dto.TabelaDto;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** As tabelas aleatórias de cada pessoa. A de outra responde 404. */
@Service
public class TabelaService {

    private final TabelaSalvaRepository tabelas;
    private final FonteAleatoria fonte;

    public TabelaService(TabelaSalvaRepository tabelas, FonteAleatoria fonte) {
        this.tabelas = tabelas;
        this.fonte = fonte;
    }

    @Transactional(readOnly = true)
    public List<TabelaDto> listar(long usuarioId) {
        return tabelas.findByUsuarioIdOrderByNomeAscIdAsc(usuarioId).stream().map(TabelaDto::de).toList();
    }

    @Transactional
    public TabelaDto criar(long usuarioId, PedidoDeTabela pedido) {
        TabelaAleatoria.ler(pedido.texto()); // confere antes de guardar
        return TabelaDto.de(tabelas.save(new TabelaSalva(usuarioId, pedido)));
    }

    @Transactional
    public TabelaDto editar(long id, long usuarioId, PedidoDeTabela pedido) {
        TabelaAleatoria.ler(pedido.texto());
        TabelaSalva tabela = minha(id, usuarioId);
        tabela.reescrever(pedido);
        return TabelaDto.de(tabela);
    }

    @Transactional
    public void apagar(long id, long usuarioId) {
        tabelas.delete(minha(id, usuarioId));
    }

    @Transactional(readOnly = true)
    public TabelaAleatoria.Sorteado sortear(long id, long usuarioId) {
        return TabelaAleatoria.ler(minha(id, usuarioId).getTexto()).sortear(fonte);
    }

    private TabelaSalva minha(long id, long usuarioId) {
        return tabelas.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Tabela não encontrada"));
    }
}
