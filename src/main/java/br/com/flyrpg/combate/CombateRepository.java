package br.com.flyrpg.combate;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CombateRepository extends JpaRepository<Combate, Long> {

    Optional<Combate> findByCampanhaId(long campanhaId);
}
