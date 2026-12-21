package br.com.flyrpg.mapa;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FichaRepository extends JpaRepository<Ficha, Long> {

    List<Ficha> findByCampanhaIdOrderByIdAsc(long campanhaId);

    Optional<Ficha> findByIdAndCampanhaId(long id, long campanhaId);

    boolean existsByCampanhaIdAndPersonagemId(long campanhaId, long personagemId);

    boolean existsByCampanhaIdAndXAndY(long campanhaId, int x, int y);
}
