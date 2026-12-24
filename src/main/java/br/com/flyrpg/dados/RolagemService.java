package br.com.flyrpg.dados;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import br.com.flyrpg.dados.dto.PedidoDeRolagem;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.dados.dto.RolagemNaMesaDto;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.domain.Limit;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Rola no servidor e guarda no histórico: ninguém "rola" mandando o resultado pronto. */
@Service
public class RolagemService {

    public static final int HISTORICO_MAXIMO = 100;

    private final Rolador rolador;
    private final RolagemSalvaRepository rolagens;

    private final CampanhaService campanhas;
    private final PersonagemService personagens;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public RolagemService(Rolador rolador, RolagemSalvaRepository rolagens, CampanhaService campanhas,
                          PersonagemService personagens, UsuarioRepository usuarios, ApplicationEventPublisher eventos) {
        this.eventos = eventos;
        this.rolador = rolador;
        this.rolagens = rolagens;
        this.campanhas = campanhas;
        this.personagens = personagens;
        this.usuarios = usuarios;
    }

    @Transactional
    public RolagemDto rolar(long usuarioId, PedidoDeRolagem pedido) {
        if (pedido.personagemId() != null) {
            personagens.doDono(pedido.personagemId(), usuarioId);
        }
        Long campanhaId = pedido.campanhaId();
        if (pedido.secreta()) {
            if (campanhaId == null) {
                throw new ProibidoException("Rolagem secreta é do mestre, dentro da campanha");
            }
            campanhas.doMestre(campanhaId, usuarioId);
        } else if (campanhaId != null) {
            campanhas.membroDe(campanhaId, usuarioId);
        } else if (pedido.personagemId() != null) {
            campanhaId = campanhas.campanhaDoPersonagem(pedido.personagemId()).orElse(null);
        }
        return salvar(usuarioId, pedido.personagemId(), pedido.descricao(), pedido.expressao(), pedido.modo(),
                campanhaId, pedido.secreta());
    }

    /** Usado também pelos outros módulos (ex.: o teste contra a morte do personagem). */
    @Transactional
    public RolagemDto rolar(long usuarioId, Long personagemId, String descricao, String expressao, Modo modo) {
        Long campanhaId = personagemId == null ? null : campanhas.campanhaDoPersonagem(personagemId).orElse(null);
        return salvar(usuarioId, personagemId, descricao, expressao, modo, campanhaId, false);
    }

    /** Uma rolagem do mestre na campanha dele. Quem chama confere que é o mestre. */
    @Transactional
    public RolagemDto rolarNaCampanha(long usuarioId, long campanhaId, String descricao, String expressao, Modo modo,
                                      boolean secreta) {
        return salvar(usuarioId, null, descricao, expressao, modo, campanhaId, secreta);
    }

    private RolagemDto salvar(long usuarioId, Long personagemId, String descricao, String expressao, Modo modo,
                              Long campanhaId, boolean secreta) {
        RolagemSalva salva = new RolagemSalva(usuarioId, personagemId, descricao, rolador.rolar(expressao, modo));
        salva.mostrarNaMesa(campanhaId, secreta);
        RolagemDto salvaDto = RolagemDto.de(rolagens.save(salva));
        if (campanhaId != null) {
            // A mesa ao vivo avisa quem está conectado; a rolagem secreta só vai para o mestre
            eventos.publishEvent(new EventoDaMesa(campanhaId, "rolagem", secreta, null));
        }
        return salvaDto;
    }

    /** O que a mesa rolou, da mais nova para a mais velha. As secretas só vão para o mestre. */
    @Transactional(readOnly = true)
    public List<RolagemNaMesaDto> daMesa(long campanhaId, long usuarioId, int quantas) {
        boolean souMestre = campanhas.membroDe(campanhaId, usuarioId).ehMestre();
        Limit limite = Limit.of(Math.clamp(quantas, 1, HISTORICO_MAXIMO));
        List<RolagemSalva> lista = souMestre
                ? rolagens.findByCampanhaIdOrderByCriadoEmDescIdDesc(campanhaId, limite)
                : rolagens.findByCampanhaIdAndSecretaFalseOrderByCriadoEmDescIdDesc(campanhaId, limite);

        Map<Long, String> quem = usuarios.findAllById(lista.stream().map(RolagemSalva::getUsuarioId).distinct().toList())
                .stream().collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
        Map<Long, String> nomes = personagens
                .porIds(lista.stream().map(RolagemSalva::getPersonagemId).filter(Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(Personagem::getId, Personagem::getNome));
        return lista.stream()
                .map(r -> new RolagemNaMesaDto(quem.get(r.getUsuarioId()),
                        r.getPersonagemId() == null ? null : nomes.get(r.getPersonagemId()),
                        r.isSecreta(), RolagemDto.de(r)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RolagemDto> historico(long usuarioId, int quantas) {
        int limite = Math.clamp(quantas, 1, HISTORICO_MAXIMO);
        return rolagens.findByUsuarioIdOrderByCriadoEmDescIdDesc(usuarioId, Limit.of(limite)).stream()
                .map(RolagemDto::de)
                .toList();
    }
}
