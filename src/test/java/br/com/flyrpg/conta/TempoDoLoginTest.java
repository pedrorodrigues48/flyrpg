package br.com.flyrpg.conta;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.flyrpg.conta.dto.PedidoDeLogin;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/** O trabalho do login é o mesmo com e-mail que existe e que não existe: o tempo não conta quem tem conta. */
class TempoDoLoginTest {

    private final UsuarioRepository usuarios = mock();
    private final PasswordEncoder senhas = mock();

    @Test
    @DisplayName("E-mail que não existe: compara com um hash falso e recusa, mesmo se a comparação der certo")
    void emailQueNaoExiste() {
        when(senhas.encode(any())).thenReturn("hash-de-ninguem");
        when(senhas.matches(any(), any())).thenReturn(true);
        when(usuarios.findByEmail("nina@flyrpg.dev")).thenReturn(Optional.empty());

        recusa("nina@flyrpg.dev");

        verify(senhas).matches("dado-de-vinte", "hash-de-ninguem");
    }

    @Test
    @DisplayName("E-mail que existe: compara uma vez, com o hash da conta")
    void emailQueExiste() {
        when(usuarios.findByEmail("lia@flyrpg.dev")).thenReturn(Optional.of(new Usuario("lia@flyrpg.dev", "hash-da-lia", "Lia")));

        recusa("lia@flyrpg.dev");

        verify(senhas).matches(any(), eq("hash-da-lia"));
    }

    private void recusa(String email) {
        ContaService contas = new ContaService(usuarios, senhas, mock(), new LimiteDeTentativas(), mock(), Cadastro.ABERTO);
        assertThatThrownBy(() -> contas.entrar(new PedidoDeLogin(email, "dado-de-vinte"), "200.1.1.1"))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }
}
