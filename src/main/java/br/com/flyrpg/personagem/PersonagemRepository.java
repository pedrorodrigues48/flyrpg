package br.com.flyrpg.personagem;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonagemRepository extends JpaRepository<Personagem, Long> {

    List<Personagem> findByDonoIdOrderByNomeAsc(long donoId);
}
