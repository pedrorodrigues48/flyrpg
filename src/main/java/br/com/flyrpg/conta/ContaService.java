package br.com.flyrpg.conta;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.comum.ProibidoException;
import br.com.flyrpg.conta.dto.ContaDto;
import br.com.flyrpg.conta.dto.PedidoDeCadastro;
import br.com.flyrpg.conta.dto.PedidoDeLogin;
import br.com.flyrpg.conta.dto.TokenDeAcesso;
import br.com.flyrpg.conta.dto.TrocaDeSenha;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Os casos de uso da conta: cadastrar, entrar, ver os próprios dados e trocar a senha. */
@Service
public class ContaService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final EmissorDeToken emissor;
    private final LimiteDeTentativas tentativas;
    private final ApplicationEventPublisher eventos;
    private final Cadastro cadastro;

    public ContaService(UsuarioRepository usuarios, PasswordEncoder senhas, EmissorDeToken emissor,
                        LimiteDeTentativas tentativas, ApplicationEventPublisher eventos,
                        @Value("${flyrpg.cadastro}") Cadastro cadastro) {
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.emissor = emissor;
        this.tentativas = tentativas;
        this.eventos = eventos;
        this.cadastro = cadastro;
    }

    @Transactional
    public ContaDto cadastrar(PedidoDeCadastro pedido) {
        // Antes de olhar o e-mail: com o cadastro fechado, a resposta não conta quem já tem conta
        if (cadastro != Cadastro.ABERTO) {
            throw new ProibidoException("O cadastro está fechado.");
        }
        String email = normalizar(pedido.email());
        if (usuarios.existsByEmail(email)) {
            throw new EmailJaCadastradoException(email);
        }
        Usuario novo = new Usuario(email, embaralhar(pedido.senha()), pedido.nome().strip());
        return ContaDto.de(usuarios.save(novo));
    }

    /** @param endereco de onde veio o pedido, para o limite de tentativas */
    @Transactional(readOnly = true)
    public TokenDeAcesso entrar(PedidoDeLogin pedido, String endereco) {
        String email = normalizar(pedido.email());
        tentativas.contar(email, endereco);
        Usuario usuario = usuarios.findByEmail(email)
                .filter(encontrado -> senhas.matches(pedido.senha(), encontrado.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
        tentativas.zerar(email, endereco);
        return emissor.emitirPara(usuario);
    }

    @Transactional(readOnly = true)
    public ContaDto buscar(long id) {
        return usuarios.findById(id)
                .map(ContaDto::de)
                .orElseThrow(() -> new NaoEncontradoException("Conta não encontrada"));
    }

    /** Quem troca continua dentro, com o token novo. Todos os outros logins caem. */
    @Transactional
    public TokenDeAcesso trocarSenha(long usuarioId, TrocaDeSenha pedido, String endereco) {
        Usuario usuario = conferirSenha(usuarioId, pedido.atual(), endereco);
        usuario.trocarSenha(embaralhar(pedido.nova())); // o JPA grava a mudança no fim da transação
        eventos.publishEvent(new LoginsDerrubados(usuarioId));
        return emissor.emitirPara(usuario);
    }

    /** Para o que é sério demais para só o login bastar: um celular desbloqueado não troca a senha de ninguém. */
    Usuario conferirSenha(long usuarioId, String senha, String endereco) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Conta não encontrada"));
        tentativas.contar(usuario.getEmail(), endereco);
        if (!senhas.matches(senha, usuario.getSenhaHash())) {
            throw new SenhaAtualErradaException();
        }
        tentativas.zerar(usuario.getEmail(), endereco);
        return usuario;
    }

    /** O BCrypt aceita até 72 bytes, e uma letra com acento ou um emoji ocupa mais de um. */
    private String embaralhar(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Senha grande demais: use menos caracteres, acentos ou emojis");
        }
        return senhas.encode(senha);
    }

    /** "Pedro@Email.com" e "pedro@email.com" são a mesma conta. */
    private static String normalizar(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
