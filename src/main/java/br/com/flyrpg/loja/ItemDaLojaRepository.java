package br.com.flyrpg.loja;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemDaLojaRepository extends JpaRepository<ItemDaLoja, Long> {

    List<ItemDaLoja> findByLojaIdInOrderByNomeAscIdAsc(Collection<Long> lojas);

    Optional<ItemDaLoja> findByLojaIdAndCodigo(long lojaId, String codigo);

    Optional<ItemDaLoja> findByIdAndLojaId(long id, long lojaId);
}
