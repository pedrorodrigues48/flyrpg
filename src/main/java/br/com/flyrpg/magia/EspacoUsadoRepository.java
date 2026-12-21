package br.com.flyrpg.magia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspacoUsadoRepository extends JpaRepository<EspacoUsado, EspacoUsado.Chave> {

    List<EspacoUsado> findByChavePersonagemId(long personagemId);
}
