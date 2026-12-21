package br.com.flyrpg.conta;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** O Spring Data lê o nome dos métodos e escreve o SQL sozinho. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
