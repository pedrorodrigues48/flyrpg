package br.com.flyrpg.conta;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conta.dto.ContaDto;
import br.com.flyrpg.conta.dto.PedidoDeCadastro;
import br.com.flyrpg.conta.dto.PedidoDeLogin;
import br.com.flyrpg.conta.dto.TokenDeAcesso;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Os casos de uso da conta: cadastrar, entrar e ver os próprios dados. */
@Service
public class ContaService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final EmissorDeToken emissor;

    public ContaService(UsuarioRepository usuarios, PasswordEncoder senhas, EmissorDeToken emissor) {
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.emissor = emissor;
    }

    @Transactional
    public ContaDto cadastrar(PedidoDeCadastro pedido) {
        String email = normalizar(pedido.email());
        if (usuarios.existsByEmail(email)) {
            throw new EmailJaCadastradoException(email);
        }
        Usuario novo = new Usuario(email, senhas.encode(pedido.senha()), pedido.nome().strip());
        return ContaDto.de(usuarios.save(novo));
    }

    @Transactional(readOnly = true)
    public TokenDeAcesso entrar(PedidoDeLogin pedido) {
        Usuario usuario = usuarios.findByEmail(normalizar(pedido.email()))
                .filter(encontrado -> senhas.matches(pedido.senha(), encontrado.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
        return emissor.emitirPara(usuario);
    }

    @Transactional(readOnly = true)
    public ContaDto buscar(long id) {
        return usuarios.findById(id)
                .map(ContaDto::de)
                .orElseThrow(() -> new NaoEncontradoException("Conta não encontrada"));
    }

    /** "Pedro@Email.com" e "pedro@email.com" são a mesma conta. */
    private static String normalizar(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
