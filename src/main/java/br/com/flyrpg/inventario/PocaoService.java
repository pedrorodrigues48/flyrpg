package br.com.flyrpg.inventario;

import br.com.flyrpg.condicao.EstadoService;
import br.com.flyrpg.condicao.dto.EstadoDto;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.inventario.dto.InventarioDto;
import br.com.flyrpg.inventario.dto.PocaoBebidaDto;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Beber uma poção que cura: rola, soma no PV e gasta uma. Quem está caído também bebe, pela mão de um aliado. */
@Service
public class PocaoService {

    private final PersonagemService personagens;
    private final CatalogoDeItens catalogo;
    private final InventarioService inventarios;
    private final EstadoService estados;
    private final RolagemService rolagens;

    public PocaoService(PersonagemService personagens, CatalogoDeItens catalogo, InventarioService inventarios,
                        EstadoService estados, RolagemService rolagens) {
        this.personagens = personagens;
        this.catalogo = catalogo;
        this.inventarios = inventarios;
        this.estados = estados;
        this.rolagens = rolagens;
    }

    @Transactional
    public PocaoBebidaDto beber(long personagemId, long usuarioId, String codigo) {
        personagens.doDono(personagemId, usuarioId);
        CatalogoDeItens.Achado pocao = catalogo.emUso(List.of(codigo)).get(codigo);
        String cura = pocao == null || pocao.item().magico() == null ? null : pocao.item().magico().cura();
        if (cura == null) {
            throw new RegraVioladaException(List.of("Esse item não é uma poção que cura"));
        }
        InventarioDto depois = inventarios.remover(personagemId, usuarioId, codigo, 1); // confere que ele tem uma
        RolagemDto rolagem = Dano.fixo(cura) ? null
                : rolagens.rolar(usuarioId, personagemId, "Bebeu: " + pocao.item().nome(), cura, Modo.NORMAL);
        int valor = rolagem == null ? Integer.parseInt(cura) : rolagem.total();
        int antes = estados.ver(personagemId, usuarioId).pv().atual();
        EstadoDto estado = estados.curar(personagemId, usuarioId, valor);
        return new PocaoBebidaDto(pocao.item().nome(), rolagem, estado.pv().atual() - antes, depois);
    }
}
