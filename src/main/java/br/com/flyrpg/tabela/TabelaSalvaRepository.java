package br.com.flyrpg.tabela;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TabelaSalvaRepository extends JpaRepository<TabelaSalva, Long> {

    List<TabelaSalva> findByUsuarioIdOrderByNomeAscIdAsc(long usuarioId);

    Optional<TabelaSalva> findByIdAndUsuarioId(long id, long usuarioId);
}
