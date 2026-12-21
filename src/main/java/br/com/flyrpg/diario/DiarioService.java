package br.com.flyrpg.diario;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.diario.dto.AnotacaoDto;
import br.com.flyrpg.diario.dto.PedidoDeAnotacao;
import br.com.flyrpg.personagem.PersonagemService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O diário do personagem. Só o dono lê e escreve. */
@Service
public class DiarioService {

    private final PersonagemService personagens;
    private final AnotacaoRepository anotacoes;

    public DiarioService(PersonagemService personagens, AnotacaoRepository anotacoes) {
        this.personagens = personagens;
        this.anotacoes = anotacoes;
    }

    @Transactional(readOnly = true)
    public List<AnotacaoDto> listar(long personagemId, long usuarioId) {
        personagens.doDono(personagemId, usuarioId);
        return anotacoes.findByPersonagemIdOrderByCriadoEmDescIdDesc(personagemId).stream()
                .map(AnotacaoDto::de)
                .toList();
    }

    @Transactional
    public AnotacaoDto escrever(long personagemId, long usuarioId, PedidoDeAnotacao pedido) {
        personagens.doDono(personagemId, usuarioId);
        return AnotacaoDto.de(anotacoes.save(new Anotacao(personagemId, pedido.titulo(), pedido.texto())));
    }

    @Transactional(readOnly = true)
    public AnotacaoDto ler(long personagemId, long usuarioId, long anotacaoId) {
        return AnotacaoDto.de(buscar(personagemId, usuarioId, anotacaoId));
    }

    @Transactional
    public AnotacaoDto reescrever(long personagemId, long usuarioId, long anotacaoId, PedidoDeAnotacao pedido) {
        Anotacao anotacao = buscar(personagemId, usuarioId, anotacaoId);
        anotacao.reescrever(pedido.titulo(), pedido.texto());
        return AnotacaoDto.de(anotacao);
    }

    @Transactional
    public void apagar(long personagemId, long usuarioId, long anotacaoId) {
        anotacoes.delete(buscar(personagemId, usuarioId, anotacaoId));
    }

    private Anotacao buscar(long personagemId, long usuarioId, long anotacaoId) {
        personagens.doDono(personagemId, usuarioId);
        return anotacoes.findByIdAndPersonagemId(anotacaoId, personagemId)
                .orElseThrow(() -> new NaoEncontradoException("Anotação não encontrada"));
    }
}
