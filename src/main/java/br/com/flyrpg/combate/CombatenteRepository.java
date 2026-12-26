package br.com.flyrpg.combate;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CombatenteRepository extends JpaRepository<Combatente, Long> {

    /** Também quem o mestre tirou: é o que o desfazer precisa. */
    List<Combatente> findByCombateIdOrderByIdAsc(long combateId);

    /** Sem quem o mestre tirou. */
    List<Combatente> findByCombateIdAndForaFalseOrderByIdAsc(long combateId);

    Optional<Combatente> findByIdAndCombateIdAndForaFalse(long id, long combateId);
}
