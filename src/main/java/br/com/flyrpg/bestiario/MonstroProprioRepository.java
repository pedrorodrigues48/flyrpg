package br.com.flyrpg.bestiario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonstroProprioRepository extends JpaRepository<MonstroProprio, Long> {

    List<MonstroProprio> findByCampanhaIdOrderByNomeAsc(long campanhaId);

    Optional<MonstroProprio> findByIdAndCampanhaId(long id, long campanhaId);
}
