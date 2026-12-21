package br.com.flyrpg.encontro;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EncontroRepository extends JpaRepository<Encontro, Long> {

    List<Encontro> findByCampanhaIdOrderByIdDesc(long campanhaId);

    Optional<Encontro> findByIdAndCampanhaId(long id, long campanhaId);
}
