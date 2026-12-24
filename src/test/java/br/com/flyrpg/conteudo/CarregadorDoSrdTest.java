package br.com.flyrpg.conteudo;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.ApiTest;
import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.srd.Armaduras;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Equipamentos;
import br.com.flyrpg.regras.dnd5e.srd.Magias;
import br.com.flyrpg.regras.dnd5e.srd.Monstros;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** O catálogo do código e a tabela conteudo dizem a mesma coisa. */
class CarregadorDoSrdTest extends ApiTest {

    @Autowired
    CarregadorDoSrd carregador;

    private int quantos(TipoDeConteudo tipo) {
        return banco.queryForObject("select count(*) from conteudo where origem = 'SRD' and tipo = ?", Integer.class,
                tipo.name());
    }

    @Test
    void oCatalogoInteiroEstaNaTabela() {
        assertThat(quantos(TipoDeConteudo.RACA)).isEqualTo(Racas.todas().size());
        assertThat(quantos(TipoDeConteudo.CLASSE)).isEqualTo(Classes.todas().size());
        assertThat(quantos(TipoDeConteudo.ANTECEDENTE)).isEqualTo(Antecedentes.todos().size());
        assertThat(quantos(TipoDeConteudo.MAGIA)).isEqualTo(Magias.todas().size());
        assertThat(quantos(TipoDeConteudo.MONSTRO)).isEqualTo(Monstros.todos().size());
        assertThat(quantos(TipoDeConteudo.ITEM)).isEqualTo(Equipamentos.todos().size()
                + Armaduras.todas().size() + SrdDeTeste.catalogo("armas").size());
    }

    @Test
    void guardaOsNumerosDeCadaTipo() {
        assertThat(campo("ITEM", "cota-de-malha", "dados->'armadura'->>'caBase'")).isEqualTo("16");
        assertThat(campo("ITEM", "cota-de-malha", "dados->>'pesoEmLibras'")).isEqualTo("55.0");
        assertThat(campo("ITEM", "espada-longa", "dados->'arma'->>'dano'")).isEqualTo("1d8");
        assertThat(campo("ITEM", "corda-de-canhamo", "dados->'preco'->>'moeda'")).isEqualTo("PO");
        assertThat(campo("MAGIA", "bola-de-fogo", "dados->>'circulo'")).isEqualTo("3");
        assertThat(campo("MONSTRO", "goblin", "dados->'atributos'->>'destreza'")).isEqualTo("14");
        assertThat(campo("RACA", "anao-da-colina", "dados->'bonusDeAtributo'->>'CONSTITUICAO'")).isEqualTo("2");
    }

    private String campo(String tipo, String codigo, String expressao) {
        return banco.queryForObject("select " + expressao + " from conteudo where tipo = ? and codigo = ?",
                String.class, tipo, codigo);
    }

    @Test
    void carregarDeNovoNaoMudaNada() {
        List<Map<String, Object>> antes = banco.queryForList("select id, atualizado_em from conteudo order by id");

        carregador.carregar();

        assertThat(banco.queryForList("select id, atualizado_em from conteudo order by id")).isEqualTo(antes);
    }

    @Test
    void carregarDeNovoConsertaOSrdENaoEncostaNoQueEDeAlguem() throws Exception {
        String pedro = novoJogador("Pedro");
        postar("/api/conteudos?tipo=ITEM", pedro, "{ \"nome\": \"Tocha\", \"dados\": { \"pesoEmLibras\": 7 } }");
        banco.update("update conteudo set nome = 'Errado' where codigo = 'tocha'");

        carregador.carregar();

        assertThat(campo("ITEM", "tocha", "nome")).isEqualTo("Tocha");
        assertThat(campo("ITEM", "proprio-tocha", "dados->>'pesoEmLibras'")).startsWith("7");
    }
}
