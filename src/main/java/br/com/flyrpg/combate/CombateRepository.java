package br.com.flyrpg.combate;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CombateRepository extends JpaRepository<Combate, Long> {

    Optional<Combate> findByCampanhaId(long campanhaId);

    /**
     * Segura o combate até o fim da transação. Vem sempre antes de segurar os personagens:
     * com a mesma ordem em todo lugar, ninguém fica esperando em círculo.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Combate c where c.campanhaId = :campanhaId")
    Optional<Combate> paraMudar(long campanhaId);
}
