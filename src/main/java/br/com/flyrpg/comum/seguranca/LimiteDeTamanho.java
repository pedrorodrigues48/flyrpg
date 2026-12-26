package br.com.flyrpg.comum.seguranca;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Recusa um pedido gigante antes de ler. Cada tela já confere o tamanho da imagem ou do arquivo dela, mas só depois
 * de o corpo inteiro estar na memória: sem isto, um pedido de 2 GB derrubaria a API.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LimiteDeTamanho extends OncePerRequestFilter {

    /** O maior arquivo aceito (importar conteúdo) tem 5 MB; a folga é para os acentos e o que vem em volta. */
    static final long MAXIMO = 12L * 1024 * 1024;

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse resposta, FilterChain resto)
            throws ServletException, IOException {
        if (pedido.getContentLengthLong() > MAXIMO) {
            recusar(resposta, 413, "O arquivo é grande demais");
        } else if (pedido.getContentLengthLong() < 0 && pedido.getHeader("Transfer-Encoding") != null) {
            // Quem não diz o tamanho poderia mandar sem parar. Os navegadores sempre dizem
            recusar(resposta, 411, "Diga o tamanho do pedido (Content-Length)");
        } else {
            resto.doFilter(pedido, resposta);
        }
    }

    private static void recusar(HttpServletResponse resposta, int status, String porque) throws IOException {
        resposta.setStatus(status);
        resposta.setContentType("application/problem+json");
        resposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resposta.getWriter().write("{\"status\":" + status + ",\"title\":\"Pedido recusado\",\"detail\":\"" + porque + "\"}");
    }
}
