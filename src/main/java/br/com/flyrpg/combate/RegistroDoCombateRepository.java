package br.com.flyrpg.combate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroDoCombateRepository extends JpaRepository<RegistroDoCombate, Long> {

    List<RegistroDoCombate> findByCampanhaIdOrderByIdDesc(long campanhaId, Limit limite);

    List<RegistroDoCombate> findByCampanhaIdAndTextoDaMesaIsNotNullOrderByIdDesc(long campanhaId, Limit limite);

    Optional<RegistroDoCombate> findFirstByCombateIdOrderByIdDesc(long combateId);

    void deleteByCampanhaId(long campanhaId);

    Optional<RegistroDoCombate> findFirstByCampanhaIdAndCriadoEmBetweenOrderByRodadaDesc(long campanhaId, Instant de, Instant ate);
}
