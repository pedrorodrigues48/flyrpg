package br.com.flyrpg.mapa;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.mapa.dto.MapaDto;
import br.com.flyrpg.mapa.dto.MapaDto.FichaDto;
import br.com.flyrpg.mapa.dto.MapaDto.PersonagemFora;
import br.com.flyrpg.mapa.dto.PedidoDeFicha;
import br.com.flyrpg.mapa.dto.PedidoDeMovimento;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * O mapa simples da mesa. Todos veem; o mestre mexe em tudo e cada jogador só no próprio personagem.
 */
@Service
public class MapaService {

    private final FichaRepository fichas;
    private final CampanhaService campanhas;
    private final PersonagemService personagens;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public MapaService(FichaRepository fichas, CampanhaService campanhas, PersonagemService personagens,
                       UsuarioRepository usuarios, ApplicationEventPublisher eventos) {
        this.fichas = fichas;
        this.campanhas = campanhas;
        this.personagens = personagens;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public MapaDto ver(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        return montar(campanhaId, eu);
    }

    @Transactional
    public MapaDto colocar(long campanhaId, long usuarioId, PedidoDeFicha pedido) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        List<Ficha> naMesa = fichas.findByCampanhaIdOrderByIdAsc(campanhaId);

        Long personagemId = pedido.personagemId();
        String nome = null;
        if (personagemId != null) {
            Membro dono = campanhas.membrosDaMesa(campanhaId).stream()
                    .filter(m -> personagemId.equals(m.getPersonagemId())).findFirst()
                    .orElseThrow(() -> new NaoEncontradoException("Esse personagem não está na mesa"));
            if (!eu.ehMestre() && dono.getUsuarioId() != usuarioId) {
                throw new ProibidoException("Você só põe o seu personagem no mapa");
            }
            if (fichas.existsByCampanhaIdAndPersonagemId(campanhaId, personagemId)) {
                throw new IllegalArgumentException("Esse personagem já está no mapa");
            }
        } else {
            if (!eu.ehMestre()) {
                throw new ProibidoException("Só o mestre põe marcas no mapa");
            }
            if (pedido.nome() == null || pedido.nome().isBlank()) {
                throw new IllegalArgumentException("Dê um nome à marca");
            }
            nome = pedido.nome();
        }

        int x;
        int y;
        if (pedido.x() != null && pedido.y() != null) {
            x = pedido.x();
            y = pedido.y();
            GradeDoMapa.conferir(x, y);
            if (fichas.existsByCampanhaIdAndXAndY(campanhaId, x, y)) {
                throw new CasaOcupadaException();
            }
        } else {
            Set<Long> ocupadas = naMesa.stream().map(f -> GradeDoMapa.chave(f.getX(), f.getY()))
                    .collect(Collectors.toCollection(HashSet::new));
            if (ocupadas.size() >= GradeDoMapa.LARGURA * GradeDoMapa.ALTURA) {
                throw new IllegalArgumentException("O mapa está cheio");
            }
            int[] livre = GradeDoMapa.primeiraLivre(ocupadas);
            x = livre[0];
            y = livre[1];
        }
        fichas.save(new Ficha(campanhaId, nome, personagemId, x, y));
        return avisar(campanhaId, eu);
    }

    @Transactional
    public MapaDto mover(long campanhaId, long fichaId, long usuarioId, PedidoDeMovimento pedido) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Ficha ficha = daCampanha(campanhaId, fichaId);
        conferirQueEMinha(ficha, eu, campanhaId);
        GradeDoMapa.conferir(pedido.x(), pedido.y());
        boolean mesmaCasa = ficha.getX() == pedido.x() && ficha.getY() == pedido.y();
        if (!mesmaCasa && fichas.existsByCampanhaIdAndXAndY(campanhaId, pedido.x(), pedido.y())) {
            throw new CasaOcupadaException();
        }
        ficha.mover(pedido.x(), pedido.y());
        return avisar(campanhaId, eu);
    }

    @Transactional
    public MapaDto tirar(long campanhaId, long fichaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Ficha ficha = daCampanha(campanhaId, fichaId);
        conferirQueEMinha(ficha, eu, campanhaId);
        fichas.delete(ficha);
        return avisar(campanhaId, eu);
    }

    private MapaDto avisar(long campanhaId, Membro eu) {
        fichas.flush();
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "mapa"));
        return montar(campanhaId, eu);
    }

    private void conferirQueEMinha(Ficha ficha, Membro eu, long campanhaId) {
        if (eu.ehMestre()) {
            return;
        }
        boolean meu = ficha.getPersonagemId() != null && ficha.getPersonagemId().equals(eu.getPersonagemId());
        if (!meu) {
            throw new ProibidoException("Você só mexe no seu personagem");
        }
    }

    private MapaDto montar(long campanhaId, Membro eu) {
        List<Membro> membros = campanhas.membrosDaMesa(campanhaId);
        Map<Long, String> nomesDosUsuarios = usuarios
                .findAllById(membros.stream().map(Membro::getUsuarioId).toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
        Map<Long, Membro> donoDoPersonagem = membros.stream().filter(m -> m.getPersonagemId() != null)
                .collect(Collectors.toMap(Membro::getPersonagemId, Function.identity()));
        Map<Long, String> nomesDosPersonagens = personagens.porIds(donoDoPersonagem.keySet()).stream()
                .collect(Collectors.toMap(Personagem::getId, Personagem::getNome));

        List<Ficha> naMesa = fichas.findByCampanhaIdOrderByIdAsc(campanhaId);
        List<FichaDto> dtos = naMesa.stream().map(f -> {
            Membro dono = f.getPersonagemId() == null ? null : donoDoPersonagem.get(f.getPersonagemId());
            boolean personagem = f.getPersonagemId() != null;
            String nome = personagem ? nomesDosPersonagens.getOrDefault(f.getPersonagemId(), "?") : f.getNome();
            boolean meu = eu.ehMestre() || (personagem && f.getPersonagemId().equals(eu.getPersonagemId()));
            return new FichaDto(f.getId(), nome, personagem ? "PERSONAGEM" : "MARCA", f.getPersonagemId(),
                    dono == null ? null : nomesDosUsuarios.get(dono.getUsuarioId()), f.getX(), f.getY(), meu);
        }).toList();

        Set<Long> jaNoMapa = naMesa.stream().map(Ficha::getPersonagemId).filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<PersonagemFora> fora = donoDoPersonagem.entrySet().stream()
                .filter(e -> !jaNoMapa.contains(e.getKey()))
                .filter(e -> eu.ehMestre() || e.getValue().getUsuarioId() == eu.getUsuarioId())
                .map(e -> new PersonagemFora(e.getKey(), nomesDosPersonagens.getOrDefault(e.getKey(), "?"),
                        nomesDosUsuarios.get(e.getValue().getUsuarioId()),
                        e.getValue().getUsuarioId() == eu.getUsuarioId()))
                .sorted(java.util.Comparator.comparing(PersonagemFora::nome)).toList();
        return new MapaDto(GradeDoMapa.LARGURA, GradeDoMapa.ALTURA, dtos, fora);
    }

    private Ficha daCampanha(long campanhaId, long fichaId) {
        return fichas.findByIdAndCampanhaId(fichaId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Ficha não encontrada no mapa"));
    }
}
