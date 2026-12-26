package br.com.flyrpg.conta;

import br.com.flyrpg.comum.seguranca.ConfiguracaoDeSeguranca;
import br.com.flyrpg.comum.seguranca.PropriedadesDoToken;
import br.com.flyrpg.conta.dto.TokenDeAcesso;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/**
 * Monta e assina o JWT do login. O "sub" (subject) é o id do usuário:
 * é por ele que a API sabe quem está chamando.
 */
@Component
public class EmissorDeToken {

    private final JwtEncoder codificador;
    private final PropriedadesDoToken propriedades;

    public EmissorDeToken(JwtEncoder codificador, PropriedadesDoToken propriedades) {
        this.codificador = codificador;
        this.propriedades = propriedades;
    }

    public TokenDeAcesso emitirPara(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet dados = JwtClaimsSet.builder()
                .issuer(ConfiguracaoDeSeguranca.EMISSOR)
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(agora)
                .expiresAt(agora.plus(propriedades.validade()))
                .claim("nome", usuario.getNome())
                .claim(ConferenciaDoLogin.VERSAO, usuario.getVersaoDoLogin())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = codificador.encode(JwtEncoderParameters.from(cabecalho, dados)).getTokenValue();
        return new TokenDeAcesso(token, "Bearer", propriedades.validade().toSeconds());
    }
}
