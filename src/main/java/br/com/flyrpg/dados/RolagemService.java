package br.com.flyrpg.dados;

import br.com.flyrpg.dados.dto.PedidoDeRolagem;
import br.com.flyrpg.dados.dto.RolagemDto;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Rola no servidor e guarda no histórico: ninguém "rola" mandando o resultado pronto. */
@Service
public class RolagemService {

    public static final int HISTORICO_MAXIMO = 100;

    private final Rolador rolador;
    private final RolagemSalvaRepository rolagens;

    public RolagemService(Rolador rolador, RolagemSalvaRepository rolagens) {
        this.rolador = rolador;
        this.rolagens = rolagens;
    }

    @Transactional
    public RolagemDto rolar(long usuarioId, PedidoDeRolagem pedido) {
        return rolar(usuarioId, null, pedido.descricao(), pedido.expressao(), pedido.modo());
    }

    /** Usado também pelos outros módulos (ex.: o teste contra a morte do personagem). */
    @Transactional
    public RolagemDto rolar(long usuarioId, Long personagemId, String descricao, String expressao, Modo modo) {
        Rolagem rolagem = rolador.rolar(expressao, modo);
        return RolagemDto.de(rolagens.save(new RolagemSalva(usuarioId, personagemId, descricao, rolagem)));
    }

    @Transactional(readOnly = true)
    public List<RolagemDto> historico(long usuarioId, int quantas) {
        int limite = Math.clamp(quantas, 1, HISTORICO_MAXIMO);
        return rolagens.findByUsuarioIdOrderByCriadoEmDescIdDesc(usuarioId, Limit.of(limite)).stream()
                .map(RolagemDto::de)
                .toList();
    }
}
