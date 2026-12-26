package br.com.flyrpg.handout;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HandoutRepository extends JpaRepository<Handout, Long> {

    List<Handout> findByCampanhaIdOrderByIdDesc(long campanhaId);

    Optional<Handout> findByIdAndCampanhaId(long id, long campanhaId);

    List<Handout> findByCampanhaIdAndReveladoTrueAndReveladoEmBetweenOrderByReveladoEm(long campanhaId, Instant de, Instant ate);
}
