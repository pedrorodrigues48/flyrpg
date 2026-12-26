package br.com.flyrpg.inicio;

import br.com.flyrpg.campanha.Campanha;
import br.com.flyrpg.campanha.CampanhaRepository;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.campanha.MembroRepository;
import br.com.flyrpg.inicio.InicioDto.Cartao;
import br.com.flyrpg.inicio.InicioDto.Continuar;
import br.com.flyrpg.inicio.InicioDto.Mesa;
import br.com.flyrpg.inicio.InicioDto.Proxima;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemRepository;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.retrato.RetratoService;
import br.com.flyrpg.sessao.Sessao;
import br.com.flyrpg.sessao.SessaoRepository;
import br.com.flyrpg.sistema.SistemaDeRpg;
import br.com.flyrpg.sistema.Sistemas;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tudo parte de quem pediu: só os personagens dele e as campanhas de que ele participa, num sistema de cada vez. */
@Service
public class InicioService {

    /** Uma sessão que já começou continua sendo "a próxima" enquanto a mesa provavelmente ainda joga. */
    private static final Duration DURACAO = Duration.ofHours(6);

    private final PersonagemRepository personagens;
    private final Sistemas sistemas;
    private final RetratoService retratos;
    private final MembroRepository membros;
    private final CampanhaRepository campanhas;
    private final SessaoRepository sessoes;

    public InicioService(PersonagemRepository personagens, Sistemas sistemas, RetratoService retratos,
                         MembroRepository membros, CampanhaRepository campanhas, SessaoRepository sessoes) {
        this.personagens = personagens;
        this.sistemas = sistemas;
        this.retratos = retratos;
        this.membros = membros;
        this.campanhas = campanhas;
        this.sessoes = sessoes;
    }

    @Transactional(readOnly = true)
    public InicioDto ver(long usuarioId, Sistema sistema) {
        List<Personagem> meus = personagens.findByDonoIdAndSistemaOrderByNomeAsc(usuarioId, sistema);
        List<Membro> emTodas = membros.findByUsuarioId(usuarioId).stream()
                .sorted(Comparator.comparing(Membro::getId).reversed()).toList();
        Map<Long, Campanha> minhasCampanhas = campanhas
                .findAllById(emTodas.stream().map(Membro::getCampanhaId).toList()).stream()
                .filter(c -> c.getSistema() == sistema)
                .collect(Collectors.toMap(Campanha::getId, Function.identity()));
        List<Membro> participo = emTodas.stream().filter(m -> minhasCampanhas.containsKey(m.getCampanhaId())).toList();
        Set<Long> comRetrato = retratos.quaisTem(meus.stream().map(Personagem::getId).toList());

        List<Cartao> cartoes = meus.stream().map(p -> {
            SistemaDeRpg.Vida vida = sistemas.de(p).vida(p);
            List<Mesa> mesas = participo.stream().filter(m -> p.getId().equals(m.getPersonagemId()))
                    .map(m -> new Mesa(m.getCampanhaId(), minhasCampanhas.get(m.getCampanhaId()).getNome())).toList();
            return new Cartao(p.getId(), vida.maximo(), vida.faixa(),
                    comRetrato.contains(p.getId()), mesas);
        }).toList();
        return new InicioDto(cartoes, continuar(participo, minhasCampanhas, meus).orElse(null));
    }

    /** A campanha com a sessão marcada mais próxima; sem nenhuma marcada, a em que a pessoa entrou por último. */
    private Optional<Continuar> continuar(List<Membro> participo, Map<Long, Campanha> minhas, List<Personagem> meus) {
        Instant desde = Instant.now().minus(DURACAO);
        Optional<Sessao> proxima = participo.isEmpty() ? Optional.empty()
                : sessoes.findFirstByCampanhaIdInAndAgendadaParaAfterOrderByAgendadaParaAscIdAsc(minhas.keySet(), desde);
        return participo.stream()
                .filter(m -> proxima.isEmpty() || proxima.get().getCampanhaId() == m.getCampanhaId())
                .findFirst()
                .map(eu -> {
                    Campanha campanha = minhas.get(eu.getCampanhaId());
                    String comQuem = meus.stream().filter(p -> p.getId().equals(eu.getPersonagemId()))
                            .map(Personagem::getNome).findFirst().orElse(null);
                    return new Continuar(campanha.getId(), campanha.getNome(), campanha.getSistema(), eu.getPapel(), comQuem,
                            proxima.map(s -> new Proxima(s.getId(), s.getTitulo(), s.getAgendadaPara())).orElse(null));
                });
    }
}
