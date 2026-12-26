package br.com.flyrpg.inicio;

import br.com.flyrpg.campanha.Campanha;
import br.com.flyrpg.campanha.CampanhaRepository;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.campanha.MembroRepository;
import br.com.flyrpg.personagem.PersonagemRepository;
import br.com.flyrpg.regras.Sistema;
import java.util.Arrays;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O que a pessoa tem em cada sistema: é a primeira tela depois de entrar. */
@Service
@EnableConfigurationProperties(NomesDosSistemas.class)
public class SistemasService {

    private final NomesDosSistemas nomes;
    private final PersonagemRepository personagens;
    private final MembroRepository membros;
    private final CampanhaRepository campanhas;

    public SistemasService(NomesDosSistemas nomes, PersonagemRepository personagens, MembroRepository membros,
                           CampanhaRepository campanhas) {
        this.nomes = nomes;
        this.personagens = personagens;
        this.membros = membros;
        this.campanhas = campanhas;
    }

    @Transactional(readOnly = true)
    public List<SistemaDto> ver(long usuarioId) {
        List<Campanha> minhas = campanhas.findAllById(
                membros.findByUsuarioId(usuarioId).stream().map(Membro::getCampanhaId).toList());
        return Arrays.stream(Sistema.values())
                .map(s -> new SistemaDto(s, nomes.de(s), personagens.countByDonoIdAndSistema(usuarioId, s),
                        minhas.stream().filter(c -> c.getSistema() == s).count()))
                .toList();
    }
}
