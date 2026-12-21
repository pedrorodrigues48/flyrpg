package br.com.flyrpg.dados;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolagemSalvaRepository extends JpaRepository<RolagemSalva, Long> {

    /** "As N mais novas do usuário": o Spring Data monta o ORDER BY e o LIMIT pelo nome. */
    List<RolagemSalva> findByUsuarioIdOrderByCriadoEmDescIdDesc(long usuarioId, Limit limite);

    List<RolagemSalva> findByCampanhaIdOrderByCriadoEmDescIdDesc(long campanhaId, Limit limite);

    List<RolagemSalva> findByCampanhaIdAndSecretaFalseOrderByCriadoEmDescIdDesc(long campanhaId, Limit limite);
}
