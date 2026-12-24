package br.com.flyrpg.inventario;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemGuardadoRepository extends JpaRepository<ItemGuardado, Long> {

    List<ItemGuardado> findByPersonagemIdOrderByIdAsc(long personagemId);

    List<ItemGuardado> findByPersonagemIdAndEmUsoTrueOrderByIdAsc(long personagemId);
}
