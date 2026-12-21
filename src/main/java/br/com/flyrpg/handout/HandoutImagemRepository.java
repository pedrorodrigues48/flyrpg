package br.com.flyrpg.handout;

import java.util.Collection;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HandoutImagemRepository extends JpaRepository<HandoutImagem, Long> {

    @Query("select i.handoutId from HandoutImagem i where i.handoutId in :ids")
    Set<Long> quaisTem(Collection<Long> ids);
}
