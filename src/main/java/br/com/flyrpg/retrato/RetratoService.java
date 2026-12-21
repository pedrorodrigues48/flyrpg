package br.com.flyrpg.retrato;

import br.com.flyrpg.personagem.PersonagemService;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O retrato do personagem. Só o dono vê e troca. */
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
