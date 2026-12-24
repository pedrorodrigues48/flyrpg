package br.com.flyrpg.tesouro;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface BauRepository extends JpaRepository<Bau, Long> {

    @Modifying
    @Query(value = "insert into bau (campanha_id) values (:campanhaId) on conflict do nothing", nativeQuery = true)
    void garantir(long campanhaId);

    /** Segura o baú até o fim da transação: duas pessoas não pegam a mesma poção. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Bau b where b.campanhaId = :campanhaId")
    Optional<Bau> paraMudar(long campanhaId);
}
