package br.com.flyrpg.mapa;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface MapaRepository extends JpaRepository<Mapa, Long> {

    /** Segura o mapa até o fim da transação: duas pessoas não põem ficha na mesma casa ao mesmo tempo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Mapa m where m.campanhaId = :campanhaId")
    Optional<Mapa> paraMudar(long campanhaId);
}
