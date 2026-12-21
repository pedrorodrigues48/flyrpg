package br.com.flyrpg.campanha;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembroRepository extends JpaRepository<Membro, Long> {

    Optional<Membro> findByCampanhaIdAndUsuarioId(long campanhaId, long usuarioId);

    List<Membro> findByUsuarioId(long usuarioId);

    Optional<Membro> findFirstByPersonagemIdOrderByIdDesc(long personagemId);

    List<Membro> findByCampanhaIdOrderByIdAsc(long campanhaId);

    List<Membro> findByCampanhaIdIn(Collection<Long> campanhaIds);
}
