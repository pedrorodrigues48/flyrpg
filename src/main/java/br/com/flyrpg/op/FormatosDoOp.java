package br.com.flyrpg.op;

import br.com.flyrpg.conteudo.ConversorDeDados;
import br.com.flyrpg.conteudo.FormatoDeConteudo;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.op.Ameaca;
import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.ConteudoProprio;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Poder;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.Trilha;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** O que dá para criar no OP. Os efeitos vão dentro dos dados, junto do que os dá. */
@Configuration
public class FormatosDoOp {

    /** Um formato que só leva os dados para a classe da regra, confere e traz de volta. */
    private record Formato<T>(TipoDeConteudo tipo, Class<T> classe, Function<T, List<String>> erros, UnaryOperator<T> arrumar,
                              ConversorDeDados conversor) implements FormatoDeConteudo {

        @Override
        public Map<String, Object> conferir(String nome, Map<String, Object> dados) {
            T regra = conversor.paraRegra("", nome, dados, classe);
            List<String> encontrados = erros.apply(regra);
            if (!encontrados.isEmpty()) {
                throw new RegraVioladaException(encontrados);
            }
            return conversor.paraDados(arrumar.apply(regra));
        }

        @Override
        public Map<String, Object> mostrar(Map<String, Object> dados) {
            return dados;
        }
    }

    @Bean
    FormatoDeConteudo formatoDeOrigem(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.ORIGEM, OrigemDoAgente.class, ConteudoProprio::erros, UnaryOperator.identity(), conversor);
    }

    @Bean
    FormatoDeConteudo formatoDePoder(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.PODER, Poder.class, ConteudoProprio::erros, ConteudoProprio::arrumar, conversor);
    }

    @Bean
    FormatoDeConteudo formatoDeTrilha(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.TRILHA, Trilha.class, ConteudoProprio::erros, UnaryOperator.identity(), conversor);
    }

    @Bean
    FormatoDeConteudo formatoDeRitual(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.RITUAL, Ritual.class, ConteudoProprio::erros, UnaryOperator.identity(), conversor);
    }

    @Bean
    FormatoDeConteudo formatoDeArma(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.ARMA, ArmaDoAgente.class, ConteudoProprio::erros, UnaryOperator.identity(), conversor);
    }

    @Bean
    FormatoDeConteudo formatoDeEquipamento(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.EQUIPAMENTO, ItemDoAgente.class, ConteudoProprio::erros, UnaryOperator.identity(), conversor);
    }

    @Bean
    FormatoDeConteudo formatoDeAmeaca(ConversorDeDados conversor) {
        return new Formato<>(TipoDeConteudo.AMEACA, Ameaca.class, ConteudoProprio::erros, UnaryOperator.identity(), conversor);
    }
}
