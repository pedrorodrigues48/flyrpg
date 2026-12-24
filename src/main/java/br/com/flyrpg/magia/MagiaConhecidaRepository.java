package br.com.flyrpg.magia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MagiaConhecidaRepository extends JpaRepository<MagiaConhecida, MagiaConhecida.Chave> {

    List<MagiaConhecida> findByChavePersonagemIdAndChaveClasse(long personagemId, String classe);

    List<MagiaConhecida> findByChavePersonagemId(long personagemId);
}
