package br.com.flyrpg.mapa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MapaImagemRepository extends JpaRepository<MapaImagem, Long> {

    /** Só o tamanho em pixels, sem carregar o arquivo. */
    record Pixels(int largura, int altura) {
    }

    @Query("select new br.com.flyrpg.mapa.MapaImagemRepository$Pixels(i.largura, i.altura) from MapaImagem i where i.campanhaId = :campanhaId")
    Optional<Pixels> pixels(long campanhaId);
}
