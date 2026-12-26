package br.com.flyrpg.comum.seguranca;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class LimiteDeTamanhoTest {

    /** -1 é o pedido que não diz o tamanho: sem corpo (GET) passa, aos pedaços (chunked) não. */
    @ParameterizedTest
    @CsvSource({"5000000, , 200", "12582912, , 200", "12582913, , 413", "3000000000, , 413", "-1, , 200", "-1, chunked, 411"})
    void recusaAntesDeLer(long tamanho, String transferencia, int esperado) throws Exception {
        MockHttpServletRequest pedido = new MockHttpServletRequest("PUT", "/api/personagens/1/retrato") {
            @Override
            public long getContentLengthLong() {
                return tamanho;
            }
        };
        if (transferencia != null) {
            pedido.addHeader("Transfer-Encoding", transferencia);
        }
        MockHttpServletResponse resposta = new MockHttpServletResponse();
        MockFilterChain resto = new MockFilterChain();
        new LimiteDeTamanho().doFilter(pedido, resposta, resto);
        assertThat(resposta.getStatus()).isEqualTo(esperado);
        assertThat(resto.getRequest() != null).as("chegou na API").isEqualTo(esperado == 200);
    }
}
