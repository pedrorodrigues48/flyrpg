package br.com.flyrpg.campanha;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampanhaRepository extends JpaRepository<Campanha, Long> {

    Optional<Campanha> findByCodigoDeConvite(String codigoDeConvite);
}
