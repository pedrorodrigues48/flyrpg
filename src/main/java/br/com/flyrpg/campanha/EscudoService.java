package br.com.flyrpg.campanha;

import br.com.flyrpg.campanha.dto.EscudoDto;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.conteudo.LiberacaoService;
import br.com.flyrpg.conteudo.dto.SemAprovacaoDto;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.Personagens;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import br.com.flyrpg.sistema.SistemaDeRpg;
import br.com.flyrpg.sistema.Sistemas;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O Escudo do Mestre e a ficha dos jogadores em leitura. Tudo aqui é só do mestre. */
@Service
public class EscudoService {

    private final CampanhaService campanhas;
    private final MembroRepository membros;
    private final UsuarioRepository usuarios;
    private final Personagens todos;
    private final PersonagemService personagens;
    private final Sistemas sistemas;
    private final LiberacaoService liberacoes;

    public EscudoService(CampanhaService campanhas, MembroRepository membros, UsuarioRepository usuarios,
                         Personagens todos, PersonagemService personagens, Sistemas sistemas,
                         LiberacaoService liberacoes) {
        this.campanhas = campanhas;
        this.membros = membros;
        this.usuarios = usuarios;
        this.todos = todos;
        this.personagens = personagens;
        this.sistemas = sistemas;
        this.liberacoes = liberacoes;
    }

    @Transactional(readOnly = true)
    public EscudoDto ver(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        List<Membro> comPersonagem = membros.findByCampanhaIdOrderByIdAsc(campanhaId).stream()
                .filter(m -> m.getPersonagemId() != null).toList();
        Map<Long, PersonagemDnd5e> porId = todos.porIds(comPersonagem.stream().map(Membro::getPersonagemId).toList())
                .stream().map(PersonagemDnd5e::de).collect(Collectors.toMap(PersonagemDnd5e::getId, Function.identity()));
        Map<Long, String> nomes = usuarios.findAllById(comPersonagem.stream().map(Membro::getUsuarioId).distinct().toList())
                .stream().collect(Collectors.toMap(Usuario::getId, Usuario::getNome));

        Map<Long, List<SemAprovacaoDto>> semAprovacao = liberacoes.semAprovacao(campanhaId, usuarioId, List.copyOf(porId.keySet()));

        List<EscudoDto.Linha> grupo = comPersonagem.stream()
                .map(m -> linha(m, porId.get(m.getPersonagemId()), nomes.get(m.getUsuarioId()),
                        semAprovacao.getOrDefault(m.getPersonagemId(), List.of())))
                .filter(Objects::nonNull)
                .toList();
        return new EscudoDto(grupo);
    }

    /** A ficha de quem joga na campanha, para o mestre só olhar. */
    @Transactional(readOnly = true)
    public FichaDto fichaDe(long campanhaId, long usuarioId, long membroId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        Membro alvo = membros.findById(membroId).filter(m -> m.getCampanhaId() == campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não está na campanha"));
        if (alvo.getPersonagemId() == null) {
            throw new NaoEncontradoException("Essa pessoa ainda não escolheu um personagem");
        }
        PersonagemDnd5e personagem = todos.porIds(List.of(alvo.getPersonagemId())).stream().map(PersonagemDnd5e::de).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Personagem não encontrado"));
        return personagens.fichaDe(personagem);
    }

    private EscudoDto.Linha linha(Membro membro, PersonagemDnd5e p, String jogador, List<SemAprovacaoDto> semAprovacao) {
        if (p == null) {
            return null;
        }
        Ficha ficha = personagens.calcularFicha(p);
        SistemaDeRpg sistema = sistemas.de(p);
        SistemaDeRpg.Vida vida = sistema.vida(p);
        // Com duas classes que conjuram, a maior
        Integer cd = p.getClasses().stream().flatMap(c -> Conjuracoes.da(c.classe()).stream()).map(c -> c.cd(ficha))
                .max(Integer::compare).orElse(null);
        return new EscudoDto.Linha(membro.getId(), jogador, p.getId(), p.getNome(), p.nomeDasClasses(),
                p.getClasse().codigo(), p.getNivel(), vida.atual(), vida.maximo(), vida.temporarios(), vida.faixa(),
                ficha.classeDeArmadura(), ficha.iniciativa(), ficha.deslocamento(), ficha.percepcaoPassiva(), cd,
                sistema.condicoes(p).stream().map(SistemaDeRpg.CondicaoMarcada::nome).toList(), semAprovacao);
    }
}
