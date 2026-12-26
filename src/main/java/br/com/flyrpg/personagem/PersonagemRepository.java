package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.Sistema;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PersonagemRepository extends JpaRepository<Personagem, Long> {

    long countByDonoIdAndSistema(long donoId, Sistema sistema);

    List<Personagem> findByDonoIdAndSistemaOrderByNomeAsc(long donoId, Sistema sistema);

    /**
     * Segura os personagens até o fim da transação: quem quiser mudar o mesmo espera e lê o que ficou.
     * Sempre na ordem do id, para duas pessoas não ficarem uma esperando a outra.
     */
    @Query(nativeQuery = true, value = "select id from personagem where id in (:ids) order by id for update")
    List<Long> segurar(Collection<Long> ids);

    /** Só depois de {@link #segurar}. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Personagem p where p.id in :ids order by p.id")
    List<Personagem> lerSegurados(Collection<Long> ids);
}
