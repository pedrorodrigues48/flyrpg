package br.com.flyrpg.personagem;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import java.util.Collection;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Achar, segurar e apagar o personagem de qualquer sistema. O que é da ficha fica no serviço do sistema dele. */
@Service
public class Personagens {

    private final PersonagemRepository personagens;

    public Personagens(PersonagemRepository personagens) {
        this.personagens = personagens;
    }

    /**
     * Busca o personagem e confere se é de quem pediu: 404 se não existe, 403 se é de outro.
     * Os outros módulos (inventário, magias...) usam este método antes de mexer em qualquer coisa.
     * Numa transação que só lê, ninguém espera. Numa que muda, o personagem fica preso até ela acabar.
     */
    @Transactional(readOnly = true)
    public Personagem doDono(long personagemId, long usuarioId) {
        boolean soLeitura = TransactionSynchronizationManager.isCurrentTransactionReadOnly();
        Personagem personagem = (soLeitura ? personagens.findById(personagemId)
                : paraMudar(List.of(personagemId)).stream().findFirst())
                .orElseThrow(() -> new NaoEncontradoException("Personagem não encontrado"));
        if (!personagem.ehDe(usuarioId)) {
            throw new ProibidoException("Esse personagem não é seu");
        }
        return personagem;
    }

    /** Só para mostrar. Quem chama já conferiu quem pode ver. Para mudar, use {@link #paraMudar}. */
    @Transactional(readOnly = true)
    public List<Personagem> porIds(Collection<Long> ids) {
        return personagens.findAllById(ids);
    }

    /**
     * Para o que muda personagens pela campanha: o dano do mestre, a loja, o baú, o tesouro.
     * Peça todos de uma vez e antes de ler qualquer coisa deles. Quem chama já conferiu quem pode.
     * Primeiro segura, depois lê: a ficha fica noutra tabela, e lida junto poderia vir de antes da espera.
     */
    @Transactional
    public List<Personagem> paraMudar(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        personagens.segurar(ids);
        return personagens.lerSegurados(ids);
    }

    @Transactional
    public void apagar(long personagemId, long usuarioId) {
        personagens.delete(doDono(personagemId, usuarioId));
    }
}
