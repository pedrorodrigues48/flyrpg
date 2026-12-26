package br.com.flyrpg.personagem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.flyrpg.ApiTest;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.sistema.SistemaDeRpg;
import br.com.flyrpg.sistema.SistemaDeRpg.CondicaoMarcada;
import br.com.flyrpg.sistema.SistemaDeRpg.Resumo;
import br.com.flyrpg.sistema.SistemaDeRpg.Vida;
import br.com.flyrpg.sistema.Sistemas;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/** O D&D respondendo ao que o portal pergunta a qualquer sistema. */
class Dnd5eNoPortalTest extends ApiTest {

    @Autowired
    private Sistemas sistemas;

    @Autowired
    private Personagens personagens;

    @Autowired
    private EntityManager jpa;

    private long thorin;

    @BeforeEach
    void criarThorin() throws Exception {
        String token = novoJogador("Pedro");
        String resposta = postar("/api/personagens", token, THORIN).andReturn().getResponse().getContentAsString();
        thorin = ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    /** Sempre do banco: a criação, na mesma transação, deixou uma cópia de antes na memória. */
    private Personagem personagem() {
        jpa.clear();
        return personagens.porIds(List.of(thorin)).getFirst();
    }

    @Test
    @Transactional
    void resumoDefesaEIniciativaSaemDaFicha() {
        Personagem personagem = personagem();
        SistemaDeRpg dnd = sistemas.de(personagem);
        assertEquals(Sistema.DND_5E, dnd.sistema());
        assertEquals(new Resumo("Anão da Colina", "Guerreiro", "guerreiro", 1), dnd.resumo(personagem));
        assertEquals(10, dnd.defesa(personagem));
        assertEquals(0, dnd.iniciativa(personagem));
    }

    @Test
    @Transactional
    @DisplayName("Os PV temporários aparecem, mas não mudam a faixa que os outros veem")
    void osTemporariosNaoMudamAFaixa() {
        jpa.flush();
        banco.update("update personagem_dnd5e set pv_atual = 3, pv_temporario = 30 where personagem_id = ?", thorin);
        assertEquals(new Vida(3, 14, 30, FaixaDePv.CRITICO), sistemas.de(personagem()).vida(personagem()));
    }

    @Test
    @Transactional
    @DisplayName("A exaustão aparece no fim, sem código: não se marca pelo nome")
    void condicoes() {
        jpa.flush();
        banco.update("insert into condicao_ativa values (?, 'ENVENENADO')", thorin);
        banco.update("update personagem_dnd5e set exaustao = 2 where personagem_id = ?", thorin);
        assertEquals(List.of(new CondicaoMarcada("ENVENENADO", "Envenenado"), new CondicaoMarcada(null, "Exaustão 2")),
                sistemas.de(personagem()).condicoes(personagem()));
    }

    @Test
    void quemEDeOutroSistemaNaoTemFichaDeDnd() {
        Personagem deOutro = new Personagem(1, Sistema.OP, "Alguém") {
        };
        assertThrows(NaoEncontradoException.class, () -> PersonagemDnd5e.de(deOutro));
    }
}
