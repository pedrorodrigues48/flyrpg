package br.com.flyrpg.calendario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    List<Nota> findByCampanhaIdOrderByAnoAscMesAscDiaAscIdAsc(long campanhaId);

    Optional<Nota> findByIdAndCampanhaId(long id, long campanhaId);
}
