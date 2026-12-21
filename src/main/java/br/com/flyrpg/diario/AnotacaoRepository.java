package br.com.flyrpg.diario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnotacaoRepository extends JpaRepository<Anotacao, Long> {

    List<Anotacao> findByPersonagemIdOrderByCriadoEmDescIdDesc(long personagemId);

    /** Só acha a anotação se ela for deste personagem: a de outro vira 404. */
    Optional<Anotacao> findByIdAndPersonagemId(long id, long personagemId);
}
