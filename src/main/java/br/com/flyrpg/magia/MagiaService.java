package br.com.flyrpg.magia;

import br.com.flyrpg.magia.dto.ConjuracaoDto;
import br.com.flyrpg.magia.dto.MagiasDto;
import br.com.flyrpg.magia.dto.PedidoDeConjuracao;
import br.com.flyrpg.magia.dto.PedidoDeMagias;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.Conjuracao;
import br.com.flyrpg.regras.dnd5e.Conjurador;
import br.com.flyrpg.regras.dnd5e.Espacos;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.MagiasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.ResultadoDaConjuracao;
import br.com.flyrpg.regras.dnd5e.TabelaDeEspacos;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import br.com.flyrpg.regras.dnd5e.srd.Magias;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Escolher magias, conjurar e manter a concentração. Quem confere as regras é o Conjurador. */
@Service
public class MagiaService {

    private final PersonagemService personagens;
    private final MagiaConhecidaRepository conhecidas;
    private final EspacoUsadoRepository espacosUsados;
    private final Conjurador conjurador;

    public MagiaService(PersonagemService personagens, MagiaConhecidaRepository conhecidas,
                        EspacoUsadoRepository espacosUsados, Conjurador conjurador) {
        this.personagens = personagens;
        this.conhecidas = conhecidas;
        this.espacosUsados = espacosUsados;
        this.conjurador = conjurador;
    }

    @Transactional(readOnly = true)
    public MagiasDto ver(long personagemId, long usuarioId) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        return mostrar(personagem, conjuracaoDe(personagem), carregar(personagem));
    }

    @Transactional
    public MagiasDto escolher(long personagemId, long usuarioId, PedidoDeMagias pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem);
        MagiasDoPersonagem atual = carregar(personagem);

        MagiasDoPersonagem escolhidas = conjurador.escolher(conjuracao, personagem.getNivel(),
                personagem.getAtributos(), pedido.truques(), pedido.magias());
        // Trocar a lista não devolve espaços gastos nem derruba a concentração
        MagiasDoPersonagem depois = escolhidas.comEspacos(atual.espacos());
        if (atual.concentrandoEm() != null) {
            depois = depois.comConcentracaoEm(atual.concentrandoEm());
        }
        guardar(personagem, depois);
        return mostrar(personagem, conjuracao, depois);
    }

    @Transactional
    public ConjuracaoDto conjurar(long personagemId, long usuarioId, PedidoDeConjuracao pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem);

        ResultadoDaConjuracao resultado = conjurador.conjurar(conjuracao, carregar(personagem),
                pedido.magia(), pedido.circulo(), pedido.ritual());
        guardar(personagem, resultado.magias());
        return new ConjuracaoDto(mostrar(personagem, conjuracao, resultado.magias()),
                resultado.circuloDoEspaco(), resultado.concentracaoEncerrada());
    }

    @Transactional
    public MagiasDto encerrarConcentracao(long personagemId, long usuarioId) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        MagiasDoPersonagem depois = carregar(personagem).semConcentracao();
        guardar(personagem, depois);
        return mostrar(personagem, conjuracaoDe(personagem), depois);
    }

    /**
     * As magias do personagem como as regras entendem, ou vazio se a classe não conjura.
     * Usado também pelos descansos e pelo dano (que pode derrubar a concentração).
     */
    public Optional<MagiasDoPersonagem> doPersonagem(Personagem personagem) {
        return Conjuracoes.da(personagem.getClasse()).map(conjuracao -> carregar(personagem));
    }

    private MagiasDoPersonagem carregar(Personagem personagem) {
        Set<String> truques = new HashSet<>();
        Set<String> magias = new HashSet<>();
        for (MagiaConhecida conhecida : conhecidas.findByChavePersonagemId(personagem.getId())) {
            (conhecida.isTruque() ? truques : magias).add(conhecida.getMagia());
        }

        Espacos cheios = Conjuracoes.da(personagem.getClasse())
                .map(conjuracao -> conjuracao.espacosNo(personagem.getNivel()))
                .orElse(new Espacos(Map.of(), Map.of(), false));
        Map<Integer, Integer> usados = new HashMap<>();
        for (EspacoUsado usado : espacosUsados.findByChavePersonagemId(personagem.getId())) {
            int maximo = cheios.maximoNo(usado.getCirculo());
            if (maximo > 0) {
                // O Bruxo troca o círculo dos espaços ao subir de nível: o gasto não passa do máximo
                usados.put(usado.getCirculo(), Math.min(usado.getUsados(), maximo));
            }
        }
        Espacos espacos = new Espacos(cheios.maximo(), usados, cheios.dePacto());
        return new MagiasDoPersonagem(truques, magias, espacos, personagem.getConcentrandoEm());
    }

    /** Deixa o banco igual ao estado novo: só cria ou apaga o que mudou. */
    public void guardar(Personagem personagem, MagiasDoPersonagem novas) {
        long id = personagem.getId();

        Map<String, MagiaConhecida> noBanco = new HashMap<>();
        conhecidas.findByChavePersonagemId(id).forEach(conhecida -> noBanco.put(conhecida.getMagia(), conhecida));
        novas.truques().forEach(codigo -> manterOuCriar(noBanco, id, codigo, true));
        novas.magias().forEach(codigo -> manterOuCriar(noBanco, id, codigo, false));
        conhecidas.deleteAll(noBanco.values());

        Map<Integer, EspacoUsado> gastosNoBanco = new HashMap<>();
        espacosUsados.findByChavePersonagemId(id).forEach(usado -> gastosNoBanco.put(usado.getCirculo(), usado));
        for (Map.Entry<Integer, Integer> gasto : novas.espacos().usados().entrySet()) {
            if (gasto.getValue() == 0) {
                continue;
            }
            EspacoUsado existente = gastosNoBanco.remove(gasto.getKey());
            if (existente == null) {
                espacosUsados.save(new EspacoUsado(id, gasto.getKey(), gasto.getValue()));
            } else {
                existente.setUsados(gasto.getValue());
            }
        }
        espacosUsados.deleteAll(gastosNoBanco.values());

        personagem.concentrarEm(novas.concentrandoEm());
    }

    private void manterOuCriar(Map<String, MagiaConhecida> noBanco, long personagemId, String codigo, boolean truque) {
        if (noBanco.remove(codigo) == null) {
            conhecidas.save(new MagiaConhecida(personagemId, codigo, truque));
        }
    }

    private static Conjuracao conjuracaoDe(Personagem personagem) {
        return Conjuracoes.da(personagem.getClasse()).orElseThrow(() -> new RegraVioladaException(List.of(
                personagem.getClasse().nome() + " não conjura magias")));
    }

    private MagiasDto mostrar(Personagem personagem, Conjuracao conjuracao, MagiasDoPersonagem magias) {
        int nivel = personagem.getNivel();
        var atributos = personagem.getAtributos();

        List<MagiasDto.EspacoDto> espacos = new ArrayList<>();
        for (int circulo = 1; circulo <= TabelaDeEspacos.CIRCULO_MAXIMO; circulo++) {
            int maximo = magias.espacos().maximoNo(circulo);
            if (maximo > 0) {
                espacos.add(new MagiasDto.EspacoDto(circulo, maximo, magias.espacos().disponiveisNo(circulo)));
            }
        }
        return new MagiasDto(conjuracao.codigoDaClasse(), conjuracao.atributo(),
                conjuracao.cd(nivel, atributos), conjuracao.bonusDeAtaque(nivel, atributos), conjuracao.prepara(),
                conjuracao.truquesNo(nivel), conjuracao.limiteDeMagias(nivel, atributos),
                emOrdem(magias.truques()), emOrdem(magias.magias()),
                espacos, magias.espacos().dePacto(),
                magias.concentracao().flatMap(Magias::porCodigo).map(MagiaService::paraDto).orElse(null));
    }

    private static List<MagiasDto.MagiaDto> emOrdem(Set<String> codigos) {
        return codigos.stream()
                .map(Magias::porCodigo)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparingInt(Magia::circulo).thenComparing(Magia::nome))
                .map(MagiaService::paraDto)
                .toList();
    }

    private static MagiasDto.MagiaDto paraDto(Magia magia) {
        return new MagiasDto.MagiaDto(magia.codigo(), magia.nome(), magia.circulo(),
                magia.concentracao(), magia.ritual());
    }
}
