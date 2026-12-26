package br.com.flyrpg.tesouro;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemDoBauRepository extends JpaRepository<ItemDoBau, Long> {

    List<ItemDoBau> findByCampanhaIdOrderByNomeAscIdAsc(long campanhaId);

    Optional<ItemDoBau> findByCampanhaIdAndCodigo(long campanhaId, String codigo);
}
