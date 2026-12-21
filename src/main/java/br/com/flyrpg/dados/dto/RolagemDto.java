package br.com.flyrpg.dados.dto;

import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.Rolagem;
import br.com.flyrpg.dados.RolagemSalva;
import java.time.Instant;
import java.util.List;

/** Uma rolagem como a API mostra. */
public record RolagemDto(Long id, Long personagemId, String descricao, String expressao, Modo modo,
                         List<Rolagem.DadoRolado> dados, int bonus, int total,
                         boolean vinteNatural, boolean umNatural, Instant criadoEm) {

    public static RolagemDto de(RolagemSalva salva) {
        Rolagem rolagem = salva.comoRolagem();
        return new RolagemDto(salva.getId(), salva.getPersonagemId(), salva.getDescricao(),
                rolagem.expressao(), rolagem.modo(), rolagem.dados(), rolagem.bonus(), rolagem.total(),
                rolagem.vinteNatural(), rolagem.umNatural(), salva.getCriadoEm());
    }
}
