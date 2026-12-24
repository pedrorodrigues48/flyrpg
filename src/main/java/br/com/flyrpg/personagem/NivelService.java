package br.com.flyrpg.personagem;

import br.com.flyrpg.personagem.dto.PedidoDeSubidaDeNivel;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.personagem.dto.SubidaDeNivelDto;
import br.com.flyrpg.regras.dnd5e.ResultadoDaSubida;
import br.com.flyrpg.regras.dnd5e.SubidaDeNivel;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NivelService {

    private final PersonagemService personagens;
    private final SubidaDeNivel subidaDeNivel;
    private final FonteDasCaracteristicas caracteristicas;

    public NivelService(PersonagemService personagens, SubidaDeNivel subidaDeNivel,
                        FonteDasCaracteristicas caracteristicas) {
        this.personagens = personagens;
        this.subidaDeNivel = subidaDeNivel;
        this.caracteristicas = caracteristicas;
    }

    /** As regras decidem o que muda; aqui só se guarda o resultado. */
    @Transactional
    public SubidaDeNivelDto subir(long personagemId, long usuarioId, PedidoDeSubidaDeNivel pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        if (caracteristicas.de(personagem).foraDaConta().isEmpty()) {
            // Nada mudaria hoje: o que chegar daqui em diante já entra sozinho
            personagem.porCaracteristicasNaConta();
        }
        int antes = personagens.calcularFicha(personagem).pvMaximo();
        ResultadoDaSubida subida = subidaDeNivel.subir(personagens.dadosDaFicha(personagem), pedido.paraRegras());
        personagem.aplicar(subida);
        subida = subida.comPv(antes, personagens.calcularFicha(personagem).pvMaximo(), Progressoes.da(personagem.getClasse())
                .ganhosNo(subida.nivel(), caracteristicas.subclasseDe(personagem).orElse(null)));
        personagem.ganharPvDoNivel(subida.pvGanhos());
        return SubidaDeNivelDto.de(PersonagemDto.de(personagem), subida);
    }
}
