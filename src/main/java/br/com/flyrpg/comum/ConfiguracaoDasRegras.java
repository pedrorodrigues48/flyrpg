package br.com.flyrpg.comum;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.FonteAleatoriaPadrao;
import br.com.flyrpg.dados.Rolador;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeFicha;
import br.com.flyrpg.regras.dnd5e.Conjurador;
import br.com.flyrpg.regras.dnd5e.CriadorDePersonagem;
import br.com.flyrpg.regras.dnd5e.Descanso;
import br.com.flyrpg.regras.dnd5e.SubidaDeNivel;
import br.com.flyrpg.regras.dnd5e.srd.Magias;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * As regras do jogo são Java puro: não sabem que o Spring existe.
 * Aqui o Spring cria uma instância de cada uma pra entregar aos services.
 */
@Configuration
public class ConfiguracaoDasRegras {

    /** Os testes da API trocam esta fonte por dados "viciados", com resultados escolhidos. */
    @Bean
    FonteAleatoria fonteAleatoria() {
        return new FonteAleatoriaPadrao();
    }

    @Bean
    Rolador rolador(FonteAleatoria fonte) {
        return new Rolador(fonte);
    }

    @Bean
    CriadorDePersonagem criadorDePersonagem() {
        return new CriadorDePersonagem();
    }

    @Bean
    CalculadoraDeFicha calculadoraDeFicha() {
        return new CalculadoraDeFicha();
    }

    @Bean
    CalculadoraDeAtaques calculadoraDeAtaques() {
        return new CalculadoraDeAtaques();
    }

    @Bean
    SubidaDeNivel subidaDeNivel(FonteAleatoria fonte) {
        return new SubidaDeNivel(fonte);
    }

    /** O Conjurador procura as magias no catálogo do SRD (na Etapa D, também no homebrew). */
    @Bean
    Conjurador conjurador() {
        return new Conjurador(Magias::porCodigo);
    }

    @Bean
    Descanso descanso(FonteAleatoria fonte) {
        return new Descanso(fonte);
    }
}
