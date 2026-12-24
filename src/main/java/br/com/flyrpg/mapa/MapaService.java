package br.com.flyrpg.mapa;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.combate.CombateService.NoMapa;
import br.com.flyrpg.combate.CombateService;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.mapa.dto.MapaDto.FichaDto;
import br.com.flyrpg.mapa.dto.MapaDto.MonstroFora;
import br.com.flyrpg.mapa.dto.MapaDto.PersonagemFora;
import br.com.flyrpg.mapa.dto.MapaDto;
import br.com.flyrpg.mapa.dto.PedidoDeFicha;
import br.com.flyrpg.mapa.dto.PedidoDeGrade;
import br.com.flyrpg.mapa.dto.PedidoDeMovimento;
import br.com.flyrpg.mapa.dto.PedidoDeNevoa;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.retrato.Imagem;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * O mapa da mesa. O mestre mexe em tudo e cada jogador só no próprio personagem. Com névoa, o jogador só recebe
 * o que já foi revelado: nem as fichas escondidas nem a imagem inteira saem do servidor.
 */
@Service
public class MapaService {

    private final MapaRepository mapas;
    private final MapaImagemRepository imagens;
    private final FichaRepository fichas;
    private final CampanhaService campanhas;
    private final CombateService combates;
    private final PersonagemService personagens;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public MapaService(MapaRepository mapas, MapaImagemRepository imagens, FichaRepository fichas, CampanhaService campanhas,
                       CombateService combates, PersonagemService personagens, UsuarioRepository usuarios,
                       ApplicationEventPublisher eventos) {
        this.mapas = mapas;
        this.imagens = imagens;
        this.fichas = fichas;
        this.campanhas = campanhas;
        this.combates = combates;
        this.personagens = personagens;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    /** O que os outros veem quando alguém marca um ponto. Não fica guardado. */
    public record Ponto(int x, int y, String quem) {
    }

    @Transactional(readOnly = true)
    public MapaDto ver(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        return montar(mapas.findById(campanhaId).orElseGet(() -> Mapa.padrao(campanhaId)), eu);
    }

    // ---------- Fichas ----------

    @Transactional
    public MapaDto colocar(long campanhaId, long usuarioId, PedidoDeFicha pedido) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Mapa mapa = paraMudar(campanhaId);
        Nevoa nevoa = mapa.nevoa();
        Set<Long> ocupadas = ocupadas(campanhaId, nevoa.grade(), null);
        int tamanho = 1;
        String nome = null;
        if (pedido.personagemId() != null) {
            conferirPersonagem(campanhaId, eu, pedido.personagemId());
        } else if (!eu.ehMestre()) {
            throw new ProibidoException("Só o mestre põe monstros e marcas no mapa");
        } else if (pedido.combatenteId() != null) {
            tamanho = monstro(campanhaId, pedido.combatenteId()).casas();
        } else if (pedido.nome() == null || pedido.nome().isBlank()) {
            throw new IllegalArgumentException("Dê um nome à marca");
        } else {
            nome = pedido.nome();
        }

        int x;
        int y;
        if (pedido.x() != null && pedido.y() != null) {
            x = pedido.x();
            y = pedido.y();
            conferirCasa(nevoa, eu, ocupadas, x, y, tamanho);
        } else {
            GradeDoMapa grade = nevoa.grade();
            int[] livre = grade.primeiraLivre(tamanho, casa -> !ocupadas.contains(casa)
                            && (eu.ehMestre() || nevoa.mostra((int) (casa % grade.largura()), (int) (casa / grade.largura()))))
                    .orElseThrow(() -> new RegraVioladaException(List.of(eu.ehMestre() ? "Não cabe mais no mapa"
                            : "Não há casa livre no que o mestre já revelou")));
            x = livre[0];
            y = livre[1];
        }
        fichas.save(new Ficha(campanhaId, nome, pedido.personagemId(), pedido.personagemId() == null ? pedido.combatenteId() : null,
                tamanho, x, y));
        return avisar(mapa, eu);
    }

    private void conferirPersonagem(long campanhaId, Membro eu, long personagemId) {
        Membro dono = campanhas.membrosDaMesa(campanhaId).stream()
                .filter(m -> Long.valueOf(personagemId).equals(m.getPersonagemId())).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Esse personagem não está na mesa"));
        if (!eu.ehMestre() && dono.getUsuarioId() != eu.getUsuarioId()) {
            throw new ProibidoException("Você só põe o seu personagem no mapa");
        }
        if (fichas.existsByCampanhaIdAndPersonagemId(campanhaId, personagemId)) {
            throw new IllegalArgumentException("Esse personagem já está no mapa");
        }
    }

    private NoMapa monstro(long campanhaId, long combatenteId) {
        NoMapa monstro = combates.paraOMapa(campanhaId).stream()
                .filter(c -> c.combatenteId() == combatenteId && c.faixa() != null).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Esse monstro não está no combate"));
        if (fichas.existsByCombatenteId(combatenteId)) {
            throw new IllegalArgumentException("Esse monstro já está no mapa");
        }
        return monstro;
    }

    @Transactional
    public MapaDto mover(long campanhaId, long fichaId, long usuarioId, PedidoDeMovimento pedido) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Mapa mapa = paraMudar(campanhaId);
        Ficha ficha = daCampanha(campanhaId, fichaId, mapa.nevoa(), eu);
        conferirQueEMinha(ficha, eu);
        conferirCasa(mapa.nevoa(), eu, ocupadas(campanhaId, mapa.nevoa().grade(), ficha), pedido.x(), pedido.y(), ficha.getTamanho());
        ficha.mover(pedido.x(), pedido.y());
        return avisar(mapa, eu);
    }

    @Transactional
    public MapaDto tirar(long campanhaId, long fichaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Mapa mapa = paraMudar(campanhaId);
        Ficha ficha = daCampanha(campanhaId, fichaId, mapa.nevoa(), eu);
        conferirQueEMinha(ficha, eu);
        fichas.delete(ficha);
        return avisar(mapa, eu);
    }

    /**
     * A névoa vem antes de "casa ocupada": se o jogador recebesse esse aviso numa casa escondida,
     * saberia que tem alguém ali.
     */
    private static void conferirCasa(Nevoa nevoa, Membro eu, Set<Long> ocupadas, int x, int y, int tamanho) {
        nevoa.grade().conferir(x, y);
        if (!eu.ehMestre() && !nevoa.mostra(x, y)) {
            throw new RegraVioladaException(List.of("O mestre ainda não revelou essa parte do mapa"));
        }
        if (nevoa.grade().casas(x, y, tamanho).stream().anyMatch(ocupadas::contains)) {
            throw new CasaOcupadaException();
        }
    }

    /** As casas com ficha, menos as de quem está se mexendo. */
    private Set<Long> ocupadas(long campanhaId, GradeDoMapa grade, Ficha menos) {
        Map<Long, NoMapa> noCombate = noCombate(campanhaId);
        return fichas.findByCampanhaIdOrderByIdAsc(campanhaId).stream()
                .filter(f -> f != menos && !saiuDoCombate(f, noCombate))
                .flatMap(f -> grade.casas(f.getX(), f.getY(), f.getTamanho()).stream()).collect(Collectors.toSet());
    }

    // ---------- Grade, imagem e névoa: só o mestre ----------

    /** Mudar o tamanho das casas esconde tudo de novo: as reveladas passariam a cobrir outro pedaço da imagem. */
    @Transactional
    public MapaDto mudarGrade(long campanhaId, long usuarioId, PedidoDeGrade pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Mapa mapa = paraMudar(campanhaId);
        GradeDoMapa grade = imagens.pixels(campanhaId)
                .map(p -> GradeDoMapa.paraImagem(pedido.largura(), p.largura(), p.altura()))
                .orElseGet(() -> new GradeDoMapa(pedido.largura(), pedido.altura() == null ? mapa.nevoa().grade().altura() : pedido.altura()));
        trocarGrade(mapa, grade, mapa.nevoa().ligada());
        return avisar(mapa, eu);
    }

    /** Um mapa novo entra todo escondido: o mestre revela quando quiser. */
    @Transactional
    public MapaDto trocarImagem(long campanhaId, long usuarioId, byte[] arquivo) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        ImagemDoMapa.Medida medida = ImagemDoMapa.medir(arquivo);
        Mapa mapa = paraMudar(campanhaId);
        imagens.save(new MapaImagem(campanhaId, medida));
        trocarGrade(mapa, GradeDoMapa.paraImagem(mapa.nevoa().grade().largura(), medida.largura(), medida.altura()), true);
        return avisar(mapa, eu);
    }

    @Transactional
    public MapaDto tirarImagem(long campanhaId, long usuarioId) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Mapa mapa = paraMudar(campanhaId);
        imagens.deleteById(campanhaId);
        mapa.guardar(mapa.nevoa());
        return avisar(mapa, eu);
    }

    @Transactional
    public MapaDto mudarNevoa(long campanhaId, long usuarioId, PedidoDeNevoa pedido) {
        Membro eu = campanhas.doMestre(campanhaId, usuarioId);
        Mapa mapa = paraMudar(campanhaId);
        Nevoa nevoa = mapa.nevoa();
        if (pedido.ligada() != null) {
            nevoa = new Nevoa(nevoa.grade(), pedido.ligada(), nevoa.reveladas());
        }
        if (pedido.revelar() != null) {
            nevoa = nevoa.mudar(pedido.area(), pedido.revelar());
        }
        mapa.guardar(nevoa);
        return avisar(mapa, eu);
    }

    /** O mestre recebe a imagem inteira. O jogador, com névoa, recebe outra, feita só do que já foi revelado. */
    @Transactional(readOnly = true)
    public Optional<Imagem> imagem(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Nevoa nevoa = mapas.findById(campanhaId).orElseGet(() -> Mapa.padrao(campanhaId)).nevoa();
        return imagens.findById(campanhaId).map(i -> eu.ehMestre() || !nevoa.ligada() ? new Imagem(i.getTipo(), i.getImagem())
                : new Imagem("image/jpeg", ImagemDoMapa.cobrir(i.getImagem(), nevoa)));
    }

    /** Todos na mesa veem o ponto piscar. */
    @Transactional(readOnly = true)
    public void marcarPonto(long campanhaId, long usuarioId, PedidoDeMovimento onde) {
        campanhas.membroDe(campanhaId, usuarioId);
        mapas.findById(campanhaId).orElseGet(() -> Mapa.padrao(campanhaId)).nevoa().grade().conferir(onde.x(), onde.y());
        String quem = usuarios.findById(usuarioId).map(Usuario::getNome).orElse("Alguém");
        eventos.publishEvent(new EventoDaMesa(campanhaId, "ponto", false, new Ponto(onde.x(), onde.y(), quem)));
    }

    /** As fichas que ficariam de fora vão para a borda. */
    private void trocarGrade(Mapa mapa, GradeDoMapa grade, boolean ligada) {
        mapa.guardar(new Nevoa(grade, ligada, ""));
        fichas.findByCampanhaIdOrderByIdAsc(mapa.getId()).stream().filter(f -> !grade.tem(f.getX(), f.getY()))
                .forEach(f -> f.mover(Math.min(f.getX(), grade.largura() - 1), Math.min(f.getY(), grade.altura() - 1)));
    }

    // ---------- Por dentro ----------

    private Mapa paraMudar(long campanhaId) {
        return mapas.paraMudar(campanhaId).orElseGet(() -> mapas.save(Mapa.padrao(campanhaId)));
    }

    private MapaDto avisar(Mapa mapa, Membro eu) {
        fichas.flush();
        eventos.publishEvent(EventoDaMesa.de(mapa.getId(), "mapa"));
        return montar(mapa, eu);
    }

    private static boolean meu(Ficha ficha, Membro eu) {
        return ficha.getPersonagemId() != null && ficha.getPersonagemId().equals(eu.getPersonagemId());
    }

    private static void conferirQueEMinha(Ficha ficha, Membro eu) {
        if (!eu.ehMestre() && !meu(ficha, eu)) {
            throw new ProibidoException("Você só mexe no seu personagem");
        }
    }

    private Map<Long, NoMapa> noCombate(long campanhaId) {
        return combates.paraOMapa(campanhaId).stream().collect(Collectors.toMap(NoMapa::combatenteId, Function.identity()));
    }

    /** O mestre tirou o monstro do combate: a ficha fica guardada, para o desfazer, mas não aparece. */
    private static boolean saiuDoCombate(Ficha f, Map<Long, NoMapa> noCombate) {
        return f.getCombatenteId() != null && !noCombate.containsKey(f.getCombatenteId());
    }

    /** Monstro e marca na névoa o jogador não recebe. Os personagens, sim: o grupo sabe onde está. */
    private static boolean podeVer(Ficha f, Nevoa nevoa, Membro eu) {
        return eu.ehMestre() || f.getPersonagemId() != null || nevoa.mostraAlguma(f.getX(), f.getY(), f.getTamanho());
    }

    private MapaDto montar(Mapa mapa, Membro eu) {
        long campanhaId = mapa.getId();
        Nevoa nevoa = mapa.nevoa();
        List<Membro> membros = campanhas.membrosDaMesa(campanhaId);
        Map<Long, String> nomesDosUsuarios = usuarios
                .findAllById(membros.stream().map(Membro::getUsuarioId).toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
        Map<Long, Membro> donoDoPersonagem = membros.stream().filter(m -> m.getPersonagemId() != null)
                .collect(Collectors.toMap(Membro::getPersonagemId, Function.identity()));
        Map<Long, String> nomesDosPersonagens = personagens.porIds(donoDoPersonagem.keySet()).stream()
                .collect(Collectors.toMap(Personagem::getId, Personagem::getNome));
        Map<Long, NoMapa> noCombate = noCombate(campanhaId);
        Set<Long> personagensDaVez = noCombate.values().stream().filter(NoMapa::daVez).map(NoMapa::personagemId)
                .filter(Objects::nonNull).collect(Collectors.toSet());

        List<Ficha> naMesa = fichas.findByCampanhaIdOrderByIdAsc(campanhaId);
        List<FichaDto> dtos = naMesa.stream().filter(f -> !saiuDoCombate(f, noCombate)).filter(f -> podeVer(f, nevoa, eu)).map(f -> {
            boolean escondida = !nevoa.mostraAlguma(f.getX(), f.getY(), f.getTamanho());
            if (f.getCombatenteId() != null) {
                NoMapa monstro = noCombate.get(f.getCombatenteId());
                return new FichaDto(f.getId(), monstro.nome(), "MONSTRO", null, null, f.getX(), f.getY(), eu.ehMestre(),
                        f.getTamanho(), monstro.faixa(), monstro.daVez(), escondida);
            }
            Membro dono = f.getPersonagemId() == null ? null : donoDoPersonagem.get(f.getPersonagemId());
            boolean personagem = f.getPersonagemId() != null;
            return new FichaDto(f.getId(), personagem ? nomesDosPersonagens.getOrDefault(f.getPersonagemId(), "?") : f.getNome(),
                    personagem ? "PERSONAGEM" : "MARCA", f.getPersonagemId(),
                    dono == null ? null : nomesDosUsuarios.get(dono.getUsuarioId()), f.getX(), f.getY(),
                    eu.ehMestre() || meu(f, eu), f.getTamanho(), null,
                    personagem && personagensDaVez.contains(f.getPersonagemId()), escondida);
        }).toList();

        Set<Long> jaNoMapa = naMesa.stream().map(Ficha::getPersonagemId).filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<PersonagemFora> fora = donoDoPersonagem.entrySet().stream()
                .filter(e -> !jaNoMapa.contains(e.getKey()))
                .filter(e -> eu.ehMestre() || e.getValue().getUsuarioId() == eu.getUsuarioId())
                .map(e -> new PersonagemFora(e.getKey(), nomesDosPersonagens.getOrDefault(e.getKey(), "?"),
                        nomesDosUsuarios.get(e.getValue().getUsuarioId()),
                        e.getValue().getUsuarioId() == eu.getUsuarioId()))
                .sorted(Comparator.comparing(PersonagemFora::nome)).toList();
        Set<Long> monstrosNoMapa = naMesa.stream().map(Ficha::getCombatenteId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<MonstroFora> monstrosFora = !eu.ehMestre() ? List.of() : noCombate.values().stream()
                .filter(c -> c.faixa() != null && !monstrosNoMapa.contains(c.combatenteId()))
                .sorted(Comparator.comparing(NoMapa::combatenteId))
                .map(c -> new MonstroFora(c.combatenteId(), c.nome())).toList();
        return new MapaDto(nevoa.grade().largura(), nevoa.grade().altura(), GradeDoMapa.METROS_POR_CASA, dtos, fora, monstrosFora,
                nevoa.ligada(), nevoa.ligada() ? nevoa.reveladas() : null,
                imagens.existsById(campanhaId) ? mapa.getVersao() : null);
    }

    /** A que o jogador não pode ver responde como se não existisse. */
    private Ficha daCampanha(long campanhaId, long fichaId, Nevoa nevoa, Membro eu) {
        return fichas.findByIdAndCampanhaId(fichaId, campanhaId).filter(f -> podeVer(f, nevoa, eu))
                .orElseThrow(() -> new NaoEncontradoException("Ficha não encontrada no mapa"));
    }
}
