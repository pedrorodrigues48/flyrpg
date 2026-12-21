package br.com.flyrpg.combate;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CombatenteRepository extends JpaRepository<Combatente, Long> {

    List<Combatente> findByCombateIdOrderByIdAsc(long combateId);

    Optional<Combatente> findByIdAndCombateId(long id, long combateId);
}
