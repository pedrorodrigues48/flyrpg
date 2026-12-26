package br.com.flyrpg.caracteristica;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EscolhaGuardadaRepository extends JpaRepository<EscolhaGuardada, EscolhaGuardada.Chave> {

    List<EscolhaGuardada> findByChavePersonagemIdOrderByPosicaoAsc(long personagemId);
}
