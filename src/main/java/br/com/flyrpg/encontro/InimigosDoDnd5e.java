package br.com.flyrpg.encontro;

import br.com.flyrpg.bestiario.BestiarioService;
import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Modificadores;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro;
import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Avaliacao;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class InimigosDoDnd5e implements Inimigos {

    private final BestiarioService bestiario;

    InimigosDoDnd5e(BestiarioService bestiario) {
        this.bestiario = bestiario;
    }

    @Override
    public Sistema sistema() {
        return Sistema.DND_5E;
    }

    @Override
    public Inimigo daMesa(long campanhaId, long mestreId, String codigo, Long id) {
        return inimigo(bestiario.monstro(campanhaId, mestreId, codigo, id));
    }

    @Override
    public Inimigo emUso(String codigo, Long id) {
        return inimigo(bestiario.monstroEmUso(codigo, id));
    }

    @Override
    public Avaliacao avaliar(List<Personagem> grupo, int xpTotal) {
        List<Integer> niveis = grupo.stream().map(PersonagemDnd5e::de).map(PersonagemDnd5e::getNivel).toList();
        return niveis.isEmpty() ? null : OrcamentoDeEncontro.avaliar(niveis, xpTotal);
    }

    private static Inimigo inimigo(MonstroDto m) {
        return new Inimigo(m.conteudoId(), m.codigo(), m.nome(), m.nd(), m.xp(), m.pv(), m.classeDeArmadura(),
                Modificadores.de(m.atributos().destreza()), Monstro.casasDe(m.tamanho()));
    }
}
