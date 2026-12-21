package br.com.flyrpg.retrato;

import br.com.flyrpg.personagem.PersonagemService;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O retrato do personagem. Só o dono troca; na campanha, a mesa também vê. */
@Service
public class RetratoService {

    private final PersonagemService personagens;
    private final RetratoRepository retratos;

    public RetratoService(PersonagemService personagens, RetratoRepository retratos) {
        this.personagens = personagens;
        this.retratos = retratos;
    }

    @Transactional(readOnly = true)
    public Optional<Retrato> ver(long personagemId, long usuarioId) {
        personagens.doDono(personagemId, usuarioId);
        return retratos.findById(personagemId);
    }

    /** Para a campanha: ela já conferiu quem pode ver. */
    @Transactional(readOnly = true)
    public Optional<Retrato> doPersonagem(long personagemId) {
        return retratos.findById(personagemId);
    }

    @Transactional(readOnly = true)
    public Set<Long> quaisTem(Collection<Long> personagemIds) {
        return personagemIds.isEmpty() ? Set.of() : retratos.quaisTem(personagemIds);
    }

    @Transactional
    public void trocar(long personagemId, long usuarioId, byte[] arquivo) {
        personagens.doDono(personagemId, usuarioId);
        Imagem imagem = Imagem.de(arquivo);
        retratos.findById(personagemId).ifPresentOrElse(
                retrato -> retrato.trocar(imagem),
                () -> retratos.save(new Retrato(personagemId, imagem)));
    }

    @Transactional
    public void tirar(long personagemId, long usuarioId) {
        personagens.doDono(personagemId, usuarioId);
        retratos.deleteById(personagemId);
    }
}
