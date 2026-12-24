package br.com.flyrpg.wiki;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntradaRepository extends JpaRepository<Entrada, Long> {

    List<Entrada> findByCampanhaId(long campanhaId);

    Optional<Entrada> findByIdAndCampanhaId(long id, long campanhaId);

    List<Entrada> findByCampanhaIdAndReveladaTrueAndAtualizadoEmBetweenOrderByAtualizadoEm(long campanhaId, Instant de, Instant ate);
}
