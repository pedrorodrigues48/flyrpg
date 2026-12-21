package br.com.flyrpg.agenda;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Long> {

    List<Disponibilidade> findByCampanhaId(long campanhaId);

    void deleteByCampanhaIdAndUsuarioId(long campanhaId, long usuarioId);
}
