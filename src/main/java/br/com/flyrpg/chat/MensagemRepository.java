package br.com.flyrpg.chat;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    /** As últimas mensagens, da mais nova para a mais antiga. */
    List<Mensagem> findByCampanhaIdOrderByIdDesc(long campanhaId, Limit limite);
}
