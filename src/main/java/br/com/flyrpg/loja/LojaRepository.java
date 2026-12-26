package br.com.flyrpg.loja;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface LojaRepository extends JpaRepository<Loja, Long> {

    List<Loja> findByCampanhaIdOrderByNomeAscIdAsc(long campanhaId);

    /** Segura a loja até o fim da transação: duas pessoas não compram a última poção. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loja l where l.id = :id and l.campanhaId = :campanhaId")
    Optional<Loja> paraMudar(long id, long campanhaId);
}
