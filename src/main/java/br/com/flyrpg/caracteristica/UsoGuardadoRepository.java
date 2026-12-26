package br.com.flyrpg.caracteristica;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsoGuardadoRepository extends JpaRepository<UsoGuardado, UsoGuardado.Chave> {

    List<UsoGuardado> findByChavePersonagemId(long personagemId);
}
