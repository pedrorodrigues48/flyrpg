package br.com.flyrpg.sessao;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessaoRepository extends JpaRepository<Sessao, Long> {

    List<Sessao> findByCampanhaId(long campanhaId);

    Optional<Sessao> findByIdAndCampanhaId(long id, long campanhaId);

    Optional<Sessao> findFirstByCampanhaIdInAndAgendadaParaAfterOrderByAgendadaParaAscIdAsc(
            Collection<Long> campanhaIds, Instant desde);
}
