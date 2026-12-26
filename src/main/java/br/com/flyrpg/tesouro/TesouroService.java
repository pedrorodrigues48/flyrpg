package br.com.flyrpg.tesouro;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.inventario.InventarioService;
import br.com.flyrpg.nivel.NivelService;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.tesouro.dto.EntregaDto;
import br.com.flyrpg.tesouro.dto.PedidoDeRecompensa;
import br.com.flyrpg.tesouro.dto.PedidoDeTesouro;
import br.com.flyrpg.tesouro.dto.RecompensaDto;
import br.com.flyrpg.regras.Sistema;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O mestre distribui moedas e itens; o que chega cai direto no inventário do personagem. */
@Service
public class TesouroService {

    private final EntregaRepository entregas;
    private final CampanhaService campanhas;
    private final PersonagemService personagens;
    private final InventarioService inventarios;
    private final NivelService niveis;
    private final ApplicationEventPublisher eventos;

    public TesouroService(EntregaRepository entregas, CampanhaService campanhas, PersonagemService personagens,
                          InventarioService inventarios, NivelService niveis, ApplicationEventPublisher eventos) {
        this.entregas = entregas;
        this.campanhas = campanhas;
        this.personagens = personagens;
        this.inventarios = inventarios;
        this.niveis = niveis;
        this.eventos = eventos;
    }

    /** O registro da mesa: qualquer participante lê. */
    @Transactional(readOnly = true)
    public List<EntregaDto> listar(long campanhaId, long usuarioId) {
        campanhas.membroDe(campanhaId, usuarioId, Sistema.DND_5E);
        return entregas.findTop50ByCampanhaIdOrderByIdDesc(campanhaId).stream().map(EntregaDto::de).toList();
    }

    /** Tudo ou nada: se uma entrega falhar (item que não existe, membro sem personagem), nenhuma vale. */
    @Transactional
    public List<EntregaDto> entregar(long campanhaId, long usuarioId, PedidoDeTesouro pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        List<Membro> daMesa = campanhas.membrosDaMesa(campanhaId);
        List<EntregaDto> feitas = new ArrayList<>();
        Map<Long, PersonagemDnd5e> porMembro = personagensDe(daMesa, pedido.entregas().stream().map(PedidoDeTesouro.Entrega::membroId).toList());

        for (PedidoDeTesouro.Entrega e : pedido.entregas()) {
            PersonagemDnd5e personagem = porMembro.get(e.membroId());
            String entregue = inventarios.receberTesouro(usuarioId, personagem,
                    new Bolsa(e.pc(), e.pp(), e.pe(), e.po(), e.pl()), e.itens());
            if (entregue.isBlank()) {
                throw new RegraVioladaException(List.of("A entrega para " + personagem.getNome() + " está vazia"));
            }
            feitas.add(EntregaDto.de(entregas.save(new Entrega(campanhaId, personagem.getId(), personagem.getNome(),
                    pedido.descricao(), entregue))));
        }
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "tesouro"));
        return feitas;
    }

    /** XP e inspiração para o grupo. Quem avança por marcos recebe a inspiração e fica sem o XP, com um aviso. */
    @Transactional
    public RecompensaDto recompensar(long campanhaId, long usuarioId, PedidoDeRecompensa pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        if (pedido.xp() == 0 && !pedido.inspiracao()) {
            throw new RegraVioladaException(List.of("Escolha quanto XP dar, ou marque inspiração"));
        }
        List<Membro> daMesa = campanhas.membrosDaMesa(campanhaId);
        List<EntregaDto> feitas = new ArrayList<>();
        List<String> avisos = new ArrayList<>();
        Map<Long, PersonagemDnd5e> porMembro = personagensDe(daMesa, pedido.membros());
        for (Long membroId : pedido.membros().stream().sorted().toList()) {
            PersonagemDnd5e personagem = porMembro.get(membroId);
            List<String> ganhou = new ArrayList<>();
            if (pedido.xp() > 0) {
                if (niveis.receberXp(personagem, pedido.xp())) {
                    ganhou.add(pedido.xp() + " XP");
                } else {
                    avisos.add(personagem.getNome() + " avança por marcos: ficou sem o XP");
                }
            }
            if (pedido.inspiracao()) {
                if (personagem.isInspiracao()) {
                    avisos.add(personagem.getNome() + " já tinha inspiração: ela não acumula");
                } else {
                    personagem.setInspiracao(true);
                    ganhou.add("inspiração");
                }
            }
            if (!ganhou.isEmpty()) {
                feitas.add(EntregaDto.de(entregas.save(new Entrega(campanhaId, personagem.getId(), personagem.getNome(),
                        pedido.descricao(), String.join(", ", ganhou)))));
            }
        }
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "tesouro"));
        return new RecompensaDto(feitas, avisos);
    }

    /** Uma linha no registro, para o que não passa pela entrega do mestre (o baú e a loja). */
    @Transactional
    public void registrar(long campanhaId, PersonagemDnd5e personagem, String descricao, String oQue) {
        entregas.save(new Entrega(campanhaId, personagem.getId(), personagem.getNome(), descricao, oQue));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "tesouro"));
    }

    @Transactional
    public void registrarNoBau(long campanhaId, String descricao, String oQue) {
        entregas.save(new Entrega(campanhaId, null, "Baú do grupo", descricao, oQue));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "tesouro"));
    }

    /** O personagem de cada membro, todos presos de uma vez antes de mudar o primeiro. */
    private Map<Long, PersonagemDnd5e> personagensDe(List<Membro> daMesa, Collection<Long> membros) {
        Map<Long, Long> personagemDoMembro = new HashMap<>();
        for (Long membroId : membros) {
            Membro membro = daMesa.stream().filter(m -> m.getId().equals(membroId)).findFirst()
                    .orElseThrow(() -> new RegraVioladaException(List.of("Essa pessoa não está na campanha")));
            personagemDoMembro.put(membroId, membro.getPersonagemId());
        }
        Map<Long, PersonagemDnd5e> porId = personagens.paraMudar(personagemDoMembro.values().stream().filter(Objects::nonNull).toList())
                .stream().collect(Collectors.toMap(PersonagemDnd5e::getId, Function.identity()));
        Map<Long, PersonagemDnd5e> porMembro = new HashMap<>();
        personagemDoMembro.forEach((membro, personagem) -> porMembro.put(membro, porId.get(personagem)));
        if (porMembro.containsValue(null)) {
            throw new RegraVioladaException(List.of("Um dos jogadores ainda não escolheu personagem"));
        }
        return porMembro;
    }
}
