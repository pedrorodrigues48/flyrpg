package br.com.flyrpg.conta;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * A última conferência do token, em toda requisição. A assinatura e o prazo dizem que ele é nosso; aqui
 * se vê se o login ainda vale: a conta existe e a senha não mudou depois dele.
 */
@Component
public class ConferenciaDoLogin implements OAuth2TokenValidator<Jwt> {

    /** O nome do campo no token. */
    static final String VERSAO = "versao";

    private final UsuarioRepository usuarios;

    public ConferenciaDoLogin(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        long usuarioId = Long.parseLong(token.getSubject());
        Number versaoDoToken = token.getClaim(VERSAO);
        boolean vale = versaoDoToken != null && usuarios.findById(usuarioId)
                .filter(usuario -> usuario.getVersaoDoLogin() == versaoDoToken.intValue())
                .isPresent();
        return vale ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Esse login não vale mais", null));
    }
}
