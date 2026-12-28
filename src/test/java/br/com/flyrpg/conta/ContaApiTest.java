package br.com.flyrpg.conta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import br.com.flyrpg.comum.seguranca.ConfiguracaoDeSeguranca;
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.ResultActions;

/** Chama a API de verdade (sem abrir porta), com um PostgreSQL de verdade atrás. */
class ContaApiTest extends ApiTest {

    @Autowired
    UsuarioRepository usuarios;

    @Nested
    class Cadastro {

        @Test
        void cadastrarDevolve201ComOsDadosDaContaESemASenha() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro")
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.email").value("pedro@flyrpg.dev"))
                    .andExpect(jsonPath("$.nome").value("Pedro"))
                    .andExpect(jsonPath("$.senha").doesNotExist())
                    .andExpect(jsonPath("$.senhaHash").doesNotExist());
        }

        @Test
        void aSenhaFicaGuardadaSoComoHashBcrypt() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro");

            Usuario salvo = usuarios.findByEmail("pedro@flyrpg.dev").orElseThrow();
            assertThat(salvo.getSenhaHash())
                    .startsWith("{bcrypt}")
                    .doesNotContain("dado-de-vinte");
        }

        @Test
        void oEmailEhGuardadoEmMinusculasESemEspacos() throws Exception {
            cadastrar("  Pedro@FlyRPG.dev ", "dado-de-vinte", "Pedro")
                    .andExpect(jsonPath("$.email").value("pedro@flyrpg.dev"));
        }

        @Test
        void emailRepetidoDevolve409MesmoComOutrasMaiusculas() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro");

            cadastrar("PEDRO@flyrpg.dev", "outra-senha-boa", "Outro Pedro")
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.title").value("E-mail já cadastrado"))
                    .andExpect(jsonPath("$.detail").value("Já existe uma conta com o e-mail pedro@flyrpg.dev"));
        }

        @Test
        void dadosInvalidosDevolvem400DizendoQualCampoEstaErrado() throws Exception {
            cadastrar("isso-nao-eh-email", "curta", "")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Dados inválidos"))
                    .andExpect(jsonPath("$.campos.email").value("E-mail inválido"))
                    .andExpect(jsonPath("$.campos.senha").value("A senha precisa ter de 8 a 72 caracteres"))
                    .andExpect(jsonPath("$.campos.nome").value("Informe o nome"));

            assertThat(usuarios.count()).isZero();
        }

        @Test
        void jsonQuebradoDevolve400() throws Exception {
            api.perform(post("/api/contas").contentType(MediaType.APPLICATION_JSON).content("{ isso não é json"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("JSON inválido"))
                    .andExpect(jsonPath("$.motivo").doesNotExist());
        }

        @Test
        void campoDeTipoErradoDevolve400SemNomeDeClasse() throws Exception {
            String resposta = api.perform(post("/api/contas").contentType(MediaType.APPLICATION_JSON)
                            .content("{ \"email\": { \"a\": 1 }, \"senha\": [], \"nome\": \"Pedro\" }"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("O JSON veio quebrado ou com um campo de tipo errado"))
                    .andReturn().getResponse().getContentAsString();
            assertThat(resposta).doesNotContain("java", "flyrpg");
        }
    }

    @Nested
    class Login {

        @BeforeEach
        void temUmaConta() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro");
        }

        @Test
        void loginCertoDevolveUmTokenQueValeOitoHoras() throws Exception {
            entrar("pedro@flyrpg.dev", "dado-de-vinte")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value(not(blankOrNullString())))
                    .andExpect(jsonPath("$.tipo").value("Bearer"))
                    .andExpect(jsonPath("$.expiraEmSegundos").value(8 * 60 * 60));
        }

        @Test
        void oLoginAceitaOEmailComOutrasMaiusculas() throws Exception {
            entrar("Pedro@FlyRPG.dev", "dado-de-vinte").andExpect(status().isOk());
        }

        @Test
        void senhaErradaDevolve401() throws Exception {
            entrar("pedro@flyrpg.dev", "dado-de-seis")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha errados"));
        }

        @Test
        void emailSemContaDaAMesmaRespostaQueSenhaErrada() throws Exception {
            entrar("ninguem@flyrpg.dev", "dado-de-vinte")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha errados"));
        }
    }

    @Nested
    class QuemSouEu {

        @Autowired
        JwtEncoder codificador;

        @Test
        void comOTokenDoLoginAApiSabeQuemEstaChamando() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro");
            String token = tokenDe("pedro@flyrpg.dev", "dado-de-vinte");

            api.perform(get("/api/contas/eu").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value("pedro@flyrpg.dev"))
                    .andExpect(jsonPath("$.nome").value("Pedro"));
        }

        @Test
        void semTokenDevolve401() throws Exception {
            api.perform(get("/api/contas/eu")).andExpect(status().isUnauthorized());
        }

        @Test
        void tokenInventadoDevolve401() throws Exception {
            api.perform(get("/api/contas/eu").header("Authorization", "Bearer nao.eh.um-token"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenVencidoDevolve401() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro"); // é o usuário 1: só o prazo está errado
            Instant ontem = Instant.now().minus(1, ChronoUnit.DAYS);
            String vencido = assinar(JwtClaimsSet.builder()
                    .issuer(ConfiguracaoDeSeguranca.EMISSOR)
                    .subject("1")
                    .claim(ConferenciaDoLogin.VERSAO, 0)
                    .issuedAt(ontem)
                    .expiresAt(ontem.plus(8, ChronoUnit.HOURS))
                    .build());

            api.perform(get("/api/contas/eu").header("Authorization", "Bearer " + vencido))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenDeOutroEmissorDevolve401() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro");
            Instant agora = Instant.now();
            String deOutro = assinar(JwtClaimsSet.builder()
                    .issuer("outro-site")
                    .subject("1")
                    .claim(ConferenciaDoLogin.VERSAO, 0)
                    .issuedAt(agora)
                    .expiresAt(agora.plus(1, ChronoUnit.HOURS))
                    .build());

            api.perform(get("/api/contas/eu").header("Authorization", "Bearer " + deOutro))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenSemAVersaoDoLoginDevolve401() throws Exception {
            cadastrar("pedro@flyrpg.dev", "dado-de-vinte", "Pedro");
            Instant agora = Instant.now();
            String antigo = assinar(JwtClaimsSet.builder().issuer(ConfiguracaoDeSeguranca.EMISSOR).subject("1")
                    .issuedAt(agora).expiresAt(agora.plus(1, ChronoUnit.HOURS)).build());

            api.perform(get("/api/contas/eu").header("Authorization", "Bearer " + antigo))
                    .andExpect(status().isUnauthorized());
        }

        private String assinar(JwtClaimsSet dados) {
            JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
            return codificador.encode(JwtEncoderParameters.from(cabecalho, dados)).getTokenValue();
        }
    }

    private ResultActions cadastrar(String email, String senha, String nome) throws Exception {
        String corpo = """
                { "email": "%s", "senha": "%s", "nome": "%s" }
                """.formatted(email, senha, nome);
        return api.perform(post("/api/contas").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private ResultActions entrar(String email, String senha) throws Exception {
        String corpo = """
                { "email": "%s", "senha": "%s" }
                """.formatted(email, senha);
        return api.perform(post("/api/contas/login").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private String tokenDe(String email, String senha) throws Exception {
        String resposta = entrar(email, senha).andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    /** 40 "é" são 40 letras, mas 80 bytes: mais do que o BCrypt aceita. */
    @Test
    void senhaComMuitosAcentosERecusadaEmPortugues() throws Exception {
        postar("/api/contas", null, "{ \"email\": \"e@flyrpg.dev\", \"nome\": \"E\", \"senha\": \"" + "é".repeat(40) + "\" }")
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.detail").value("Senha grande demais: use menos caracteres, acentos ou emojis"));
    }
}
