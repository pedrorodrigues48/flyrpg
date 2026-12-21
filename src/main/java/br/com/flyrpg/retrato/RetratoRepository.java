package br.com.flyrpg.retrato;

import java.util.Collection;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RetratoRepository extends JpaRepository<Retrato, Long> {

    /** Só os ids, sem carregar as imagens. */
    @Query("select r.personagemId from Retrato r where r.personagemId in :ids")
    Set<Long> quaisTem(@Param("ids") Collection<Long> ids);
}
