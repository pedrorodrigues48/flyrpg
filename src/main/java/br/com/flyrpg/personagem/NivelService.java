package br.com.flyrpg.personagem;

import br.com.flyrpg.personagem.dto.PedidoDeSubidaDeNivel;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.personagem.dto.SubidaDeNivelDto;
import br.com.flyrpg.regras.dnd5e.ResultadoDaSubida;
import br.com.flyrpg.regras.dnd5e.SubidaDeNivel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NivelService {

    private final PersonagemService personagens;
    private final SubidaDeNivel subidaDeNivel;

    public NivelService(PersonagemService personagens, SubidaDeNivel subidaDeNivel) {
        this.personagens = personagens;
        this.subidaDeNivel = subidaDeNivel;
    }

    /** As regras decidem o que muda; aqui só se guarda o resultado. */
    @Transactional
    public SubidaDeNivelDto subir(long personagemId, long usuarioId, PedidoDeSubidaDeNivel pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        ResultadoDaSubida subida = subidaDeNivel.subir(personagem.dadosDaFicha(null, false), pedido.paraRegras());
        personagem.aplicar(subida);
        return SubidaDeNivelDto.de(PersonagemDto.de(personagem), subida);
    }
}
