package br.com.flyrpg.campanha;

import br.com.flyrpg.campanha.dto.EscudoDto;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import br.com.flyrpg.regras.dnd5e.srd.Progressoes;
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
    private final PersonagemService personagens;

    public EscudoService(CampanhaService campanhas, MembroRepository membros, UsuarioRepository usuarios,
                         PersonagemService personagens) {
        this.campanhas = campanhas;
        this.membros = membros;
        this.usuarios = usuarios;
        this.personagens = personagens;
    }

    @Transactional(readOnly = true)
    public EscudoDto ver(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        List<Membro> comPersonagem = membros.findByCampanhaIdOrderByIdAsc(campanhaId).stream()
                .filter(m -> m.getPersonagemId() != null).toList();
        Map<Long, Personagem> porId = personagens.porIds(comPersonagem.stream().map(Membro::getPersonagemId).toList())
                .stream().collect(Collectors.toMap(Personagem::getId, Function.identity()));
        Map<Long, String> nomes = usuarios.findAllById(comPersonagem.stream().map(Membro::getUsuarioId).distinct().toList())
                .stream().collect(Collectors.toMap(Usuario::getId, Usuario::getNome));

        List<EscudoDto.Linha> grupo = comPersonagem.stream()
                .map(m -> linha(m, porId.get(m.getPersonagemId()), nomes.get(m.getUsuarioId())))
                .filter(Objects::nonNull)
                .toList();
        return new EscudoDto(grupo);
    }

    /** A ficha de quem joga na campanha, para o mestre só olhar. */
    @Transactional(readOnly = true)
    public FichaDto fichaDe(long campanhaId, long usuarioId, long membroId) {
        campanhas.doMestre(campanhaId, usuarioId);
        Membro alvo = membros.findById(membroId).filter(m -> m.getCampanhaId() == campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Essa pessoa não está na campanha"));
        if (alvo.getPersonagemId() == null) {
            throw new NaoEncontradoException("Essa pessoa ainda não escolheu um personagem");
        }
        Personagem personagem = personagens.porIds(List.of(alvo.getPersonagemId())).stream().findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Personagem não encontrado"));
        return new FichaDto(PersonagemDto.de(personagem), personagens.calcularFicha(personagem),
                FichaDto.ProximoNivel.depoisDo(personagem.getNivel(), Progressoes.da(personagem.getClasse())));
    }

    private EscudoDto.Linha linha(Membro membro, Personagem p, String jogador) {
        if (p == null) {
            return null;
        }
        Ficha ficha = personagens.calcularFicha(p);
        PontosDeVida pv = p.getPontosDeVida();
        int maximo = p.getCondicoes().pvMaximoCom(ficha.pvMaximo());
        Integer cd = Conjuracoes.da(p.getClasse()).map(c -> c.cd(p.getNivel(), p.getAtributos())).orElse(null);
        return new EscudoDto.Linha(membro.getId(), jogador, p.getId(), p.getNome(), p.getClasse().nome(),
                p.getClasse().codigo(), p.getNivel(), pv.atual(), maximo, pv.temporarios(), FaixaDePv.de(pv, maximo),
                ficha.classeDeArmadura(), ficha.iniciativa(), ficha.deslocamento(), ficha.percepcaoPassiva(), cd,
                CampanhaService.nomesDasCondicoes(p.getCondicoes()));
    }
}
