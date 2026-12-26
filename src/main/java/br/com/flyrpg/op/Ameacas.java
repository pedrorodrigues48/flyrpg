package br.com.flyrpg.op;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.encontro.Inimigos;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Avaliacao;
import br.com.flyrpg.regras.op.Ameaca;
import br.com.flyrpg.regras.op.Pericia;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** As ameaças do mestre: as que ele criou e as aprovadas na campanha. O FlyRPG não traz nenhuma pronta. */
@Service
public class Ameacas implements Inimigos {

    private final ConteudoService conteudos;
    private final CampanhaService campanhas;

    public Ameacas(ConteudoService conteudos, CampanhaService campanhas) {
        this.conteudos = conteudos;
        this.campanhas = campanhas;
    }

    @Override
    public Sistema sistema() {
        return Sistema.OP;
    }

    @Transactional(readOnly = true)
    public List<ConteudoDto> listar(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.OP);
        return conteudos.naMaoDoMestre(campanhaId, usuarioId, TipoDeConteudo.AMEACA).stream()
                .map(c -> conteudos.mostrar(c, usuarioId)).toList();
    }

    @Override
    public Inimigo daMesa(long campanhaId, long mestreId, String codigo, Long id) {
        return inimigo(id == null ? Optional.empty() : conteudos.naMaoDoMestre(campanhaId, mestreId, TipoDeConteudo.AMEACA, id));
    }

    @Override
    public Inimigo emUso(String codigo, Long id) {
        return inimigo(id == null ? Optional.empty() : conteudos.emUso(id));
    }

    /** O OP não tem conta de dificuldade por XP. */
    @Override
    public Avaliacao avaliar(List<Personagem> grupo, int xpTotal) {
        return null;
    }

    /** @param conteudoId um id guardado no combate, nunca vindo de um pedido */
    Ameaca ameaca(long conteudoId) {
        return conteudos.emUso(conteudoId).map(c -> conteudos.paraRegra(c, Ameaca.class)).orElseThrow(Ameacas::naoAchei);
    }

    private Inimigo inimigo(Optional<Conteudo> conteudo) {
        Conteudo c = conteudo.orElseThrow(Ameacas::naoAchei);
        Ameaca a = conteudos.paraRegra(c, Ameaca.class);
        return new Inimigo(c.getId(), null, a.nome(), String.valueOf(a.vd()), 0, a.pv(), a.defesa(),
                a.teste(Pericia.INICIATIVA).bonus(), a.tamanho().casas());
    }

    private static NaoEncontradoException naoAchei() {
        return new NaoEncontradoException("Ameaça não encontrada");
    }
}
