package br.com.flyrpg.comum.seguranca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * Percorre todas as rotas da API e confere quem entra em cada uma. Rota nova sem linha na tabela quebra o teste:
 * quem cria precisa dizer de quem ela é.
 * <p>
 * Cada linha tem: quem pode, método, caminho e, depois de " | ", o corpo do pedido. O corpo precisa ser válido:
 * com um errado, o 400 chegaria antes da conferência de quem é a pessoa e não provaria nada.
 */
class QuemPodeOQueTest extends ApiTest {

    /** TODOS: sem login. LOGADO: qualquer conta, só com o que é dela. DONO, MEMBRO e MESTRE: do que está no caminho. */
    private static final String TABELA = """
            TODOS POST /api/contas | { "email": "nova@exemplo.dev", "senha": "dado-de-vinte", "nome": "Nova" }
            TODOS POST /api/contas/login | { "email": "caio@flyrpg.dev", "senha": "dado-de-vinte" }
            TODOS GET /api/compendio/racas
            TODOS GET /api/compendio/classes
            TODOS GET /api/compendio/antecedentes
            TODOS GET /api/compendio/idiomas
            TODOS GET /api/compendio/ferramentas
            TODOS GET /api/compendio/pericias
            TODOS GET /api/compendio/condicoes
            TODOS GET /api/compendio/armaduras
            TODOS GET /api/compendio/itens
            TODOS GET /api/compendio/magias
            TODOS GET /api/compendio/monstros
            TODOS GET /api/compendio/tabelas
            TODOS GET /api/compendio/geradores
            TODOS GET /api/compendio/geradores/{tipo}
            TODOS GET /api/compendio/personagens-prontos
            TODOS GET /api/compendio/equipamento-inicial/{codigo}

            LOGADO GET /api/contas/eu
            LOGADO GET /api/contas/eu/dados
            LOGADO GET /api/contas/eu/o-que-some
            LOGADO PUT /api/contas/eu/senha | { "atual": "errada", "nova": "dado-de-doze" }
            LOGADO POST /api/contas/eu/apagar | { "senha": "errada" }
            LOGADO GET /api/inicio
            LOGADO GET /api/inicio/sistemas
            LOGADO GET /api/op/catalogo
            LOGADO GET /api/op/agentes
            LOGADO POST /api/op/agentes | { "nome": "Rui" }
            LOGADO POST /api/op/agentes/previa | {}
            LOGADO GET /api/op/agentes/prontos
            LOGADO POST /api/op/agentes/prontos/{codigo} | {}
            LOGADO POST /api/op/agentes/importacao | {}
            LOGADO GET /api/op/ferramentas/tabelas
            LOGADO GET /api/op/ferramentas/geradores
            LOGADO GET /api/op/ferramentas/geradores/{tipo}
            LOGADO GET /api/personagens
            LOGADO GET /api/personagens/previa
            LOGADO POST /api/personagens | THORIN
            LOGADO POST /api/personagens/rolagens-de-atributos
            LOGADO POST /api/personagens/prontos/{codigo} | { "nome": "Pronto" }
            LOGADO POST /api/personagens/importacao | {}
            LOGADO GET /api/campanhas
            LOGADO POST /api/campanhas | { "nome": "Outra" }
            LOGADO GET /api/convites/{codigo}
            LOGADO POST /api/convites/{codigo} | {}
            LOGADO GET /api/conteudos ?tipo=ITEM
            LOGADO POST /api/conteudos ?tipo=ITEM | ITEM
            LOGADO GET /api/conteudos/exportacao ?tipo=ITEM
            LOGADO GET /api/conteudos/modelo ?tipo=ITEM
            LOGADO POST /api/conteudos/importacao ?tipo=ITEM | []
            LOGADO GET /api/rolagens
            LOGADO POST /api/rolagens | { "expressao": "1d20" }
            LOGADO GET /api/tabelas
            LOGADO POST /api/tabelas | { "nome": "Clima", "texto": "Sol" }

            DONO GET /api/personagens/{id}
            DONO GET /api/personagens/{id}/ficha
            DONO GET /api/personagens/{id}/sistema
            DONO GET /api/op/agentes/{agenteId}
            DONO GET /api/op/agentes/{agenteId}/exportacao
            DONO POST /api/op/agentes/{agenteId}/copias | {}
            DONO POST /api/op/agentes/{agenteId}/recursos | { "acao": "DANO", "valor": 1 }
            DONO POST /api/op/agentes/{agenteId}/condicoes | { "condicao": "CAIDO" }
            DONO DELETE /api/op/agentes/{agenteId}/condicoes/{condicao}
            DONO POST /api/op/agentes/{agenteId}/descansos | { "acoes": ["DORMIR"] }
            DONO POST /api/op/agentes/{agenteId}/itens | { "nome": "Lanterna", "quantidade": 1 }
            DONO PATCH /api/op/agentes/{agenteId}/itens/{item} | { "emUso": true }
            DONO DELETE /api/op/agentes/{agenteId}/itens/{item}
            DONO PUT /api/op/agentes/{agenteId}/prestigio | { "pontos": 20 }
            DONO GET /api/op/agentes/{agenteId}/nex
            DONO POST /api/op/agentes/{agenteId}/nex | { "trilha": "graduado" }
            DONO DELETE /api/op/agentes/{agenteId}/nex
            DONO POST /api/op/agentes/{agenteId}/atributos/{atributo}/rolagens | {}
            DONO POST /api/op/agentes/{agenteId}/pericias/{pericia}/rolagens | {}
            DONO POST /api/op/agentes/{agenteId}/ataques | {}
            DONO POST /api/op/agentes/{agenteId}/rituais/{ritual}/conjuracoes | {}
            DONO GET /api/personagens/{id}/exportacao
            DONO POST /api/personagens/{id}/copias | { "nome": "Cópia" }
            DONO GET /api/personagens/{id}/retrato
            DONO PUT /api/personagens/{id}/retrato | PNG
            DONO DELETE /api/personagens/{id}/retrato
            DONO GET /api/personagens/{id}/saberes
            DONO PUT /api/personagens/{id}/saberes | { "idiomas": [], "ferramentas": [] }
            DONO GET /api/personagens/{id}/nivel
            DONO POST /api/personagens/{id}/subir-de-nivel | { "metodoDePv": "MEDIA" }
            DONO POST /api/personagens/{id}/desfazer-nivel
            DONO PUT /api/personagens/{id}/avanco | { "avanco": "XP" }
            DONO POST /api/personagens/{id}/xp | { "quantidade": 10 }
            DONO GET /api/personagens/{id}/ataques
            DONO POST /api/personagens/{id}/ataques/{codigo}/rolagens | { "jeito": "CORPO_A_CORPO" }
            DONO POST /api/personagens/{id}/ataques/{codigo}/destruicao-divina | { "circulo": 1 }
            DONO GET /api/personagens/{id}/caracteristicas
            DONO GET /api/personagens/{id}/caracteristicas/opcoes ?chave=x
            DONO PUT /api/personagens/{id}/caracteristicas/escolhas | { "chave": "x", "opcoes": [] }
            DONO POST /api/personagens/{id}/caracteristicas/usar | { "chave": "x" }
            DONO POST /api/personagens/{id}/caracteristicas/devolver | { "chave": "x" }
            DONO POST /api/personagens/{id}/caracteristicas/encerrar | { "chave": "x" }
            DONO POST /api/personagens/{id}/caracteristicas/aplicar
            DONO PUT /api/personagens/{id}/subclasse | { "subclasse": "campeao" }
            DONO GET /api/personagens/{id}/estado
            DONO POST /api/personagens/{id}/estado/dano | { "valor": 1 }
            DONO POST /api/personagens/{id}/estado/cura | { "valor": 1 }
            DONO POST /api/personagens/{id}/estado/pv-temporarios | { "valor": 1 }
            DONO POST /api/personagens/{id}/estado/pv-temporarios/perder | { "valor": 1 }
            DONO POST /api/personagens/{id}/estado/testes-contra-morte
            DONO POST /api/personagens/{id}/estado/estabilizar
            DONO POST /api/personagens/{id}/estado/condicoes | { "condicao": "CAIDO" }
            DONO DELETE /api/personagens/{id}/estado/condicoes/{condicao}
            DONO PUT /api/personagens/{id}/estado/exaustao | { "nivel": 1 }
            DONO PUT /api/personagens/{id}/estado/inspiracao | { "tem": true }
            DONO POST /api/personagens/{id}/descansos/curto | { "dados": 0 }
            DONO POST /api/personagens/{id}/descansos/longo
            DONO GET /api/personagens/{id}/diario
            DONO POST /api/personagens/{id}/diario | { "titulo": "Dia 1", "texto": "" }
            DONO GET /api/personagens/{id}/diario/{anotacaoId}
            DONO PUT /api/personagens/{id}/diario/{anotacaoId} | { "titulo": "Dia 1", "texto": "" }
            DONO DELETE /api/personagens/{id}/diario/{anotacaoId}
            DONO GET /api/personagens/{id}/inventario
            DONO POST /api/personagens/{id}/inventario/itens | { "codigo": "tocha", "quantidade": 3 }
            DONO POST /api/personagens/{id}/inventario/itens-proprios | { "nome": "Pedra", "peso": 1, "unidade": "KG", "quantidade": 1 }
            DONO POST /api/personagens/{id}/inventario/compras | { "codigo": "tocha", "quantidade": 1 }
            DONO DELETE /api/personagens/{id}/inventario/itens/{codigo}
            DONO PUT /api/personagens/{id}/inventario/moedas | { "po": 50 }
            DONO POST /api/personagens/{id}/inventario/pagamentos | { "quantidade": 1, "moeda": "PO" }
            DONO PUT /api/personagens/{id}/inventario/itens/{codigo}/uso | { "emUso": true }
            DONO POST /api/personagens/{id}/inventario/itens/{codigo}/beber
            DONO PUT /api/personagens/{id}/inventario/itens/{codigo}/cargas | { "restantes": 1 }
            DONO POST /api/personagens/{id}/inventario/itens/{codigo}/abrir
            DONO PUT /api/personagens/{id}/inventario/equipamento | { "escudo": false }
            DONO GET /api/personagens/{id}/magias
            DONO PUT /api/personagens/{id}/magias | { "truques": ["luz", "raio-de-fogo", "maos-magicas"], "magias": ["misseis-magicos", "detectar-magia", "sono"] }
            DONO POST /api/personagens/{id}/magias/conjuracoes | { "magia": "luz" }
            DONO POST /api/personagens/{id}/magias/{codigo}/rolagens | { "circulo": 1 }
            DONO DELETE /api/personagens/{id}/magias/concentracao
            DONO GET /api/conteudos/{id}
            DONO PUT /api/conteudos/{id} | ITEM
            DONO GET /api/conteudos/{id}/exportacao
            DONO GET /api/conteudos/{id}/campanhas
            DONO PUT /api/conteudos/{id}/campanhas/{campanhaId}
            DONO PUT /api/tabelas/{id} | { "nome": "Clima", "texto": "Chuva" }
            DONO POST /api/tabelas/{id}/sorteio

            MEMBRO GET /api/campanhas/{id}
            MEMBRO GET /api/campanhas/{id}/rolagens
            MEMBRO GET /api/campanhas/{id}/membros/{membroId}/retrato
            MEMBRO PUT /api/campanhas/{id}/personagem | { "personagemId": {personagemId} }
            MEMBRO GET /api/campanhas/{campanhaId}/agenda
            MEMBRO PUT /api/campanhas/{campanhaId}/agenda | { "horarios": [] }
            MEMBRO GET /api/campanhas/{campanhaId}/bau
            MEMBRO POST /api/campanhas/{campanhaId}/bau/guardar | { "po": 1 }
            MEMBRO POST /api/campanhas/{campanhaId}/bau/pegar | { "po": 1 }
            MEMBRO GET /api/campanhas/{campanhaId}/calendario
            MEMBRO GET /api/campanhas/{campanhaId}/chat
            MEMBRO POST /api/campanhas/{campanhaId}/chat | { "texto": "Oi" }
            MEMBRO GET /api/campanhas/{campanhaId}/combate
            MEMBRO GET /api/campanhas/{campanhaId}/combate/registro
            MEMBRO POST /api/campanhas/{campanhaId}/combate/minha-iniciativa | { "modo": "NORMAL" }
            MEMBRO GET /api/campanhas/{campanhaId}/handouts
            MEMBRO GET /api/campanhas/{campanhaId}/lojas
            MEMBRO POST /api/campanhas/{campanhaId}/lojas/{lojaId}/compras | { "codigo": "tocha", "quantidade": 1 }
            MEMBRO POST /api/campanhas/{campanhaId}/lojas/{lojaId}/vendas | { "codigo": "tocha", "quantidade": 1 }
            MEMBRO GET /api/campanhas/{campanhaId}/mapa
            MEMBRO GET /api/campanhas/{campanhaId}/mapa/imagem
            MEMBRO POST /api/campanhas/{campanhaId}/mapa/ponto | { "x": 1, "y": 1 }
            MEMBRO POST /api/campanhas/{campanhaId}/mapa/fichas | { "personagemId": {personagemId} }
            MEMBRO GET /api/campanhas/{campanhaId}/sessoes
            MEMBRO GET /api/campanhas/{campanhaId}/sessoes/ultima
            MEMBRO GET /api/campanhas/{campanhaId}/tesouros
            MEMBRO GET /api/campanhas/{campanhaId}/wiki

            MESTRE GET /api/campanhas/{id}/escudo
            MESTRE GET /api/campanhas/{id}/membros/{membroId}/ficha
            MESTRE PUT /api/campanhas/{id} | { "nome": "A Mina" }
            MESTRE POST /api/campanhas/{id}/convite
            MESTRE GET /api/campanhas/{campanhaId}/monstros
            MESTRE POST /api/campanhas/{campanhaId}/monstros | MONSTRO
            MESTRE PUT /api/campanhas/{campanhaId}/monstros/{monstroId} | MONSTRO
            MESTRE GET /api/campanhas/{campanhaId}/conteudos
            MESTRE PUT /api/campanhas/{campanhaId}/conteudos/{conteudoId}
            MESTRE PUT /api/campanhas/{campanhaId}/calendario | { "meses": [{ "nome": "Um", "dias": 30 }], "semana": ["A", "B"], "hoje": { "ano": 1, "mes": 1, "dia": 1 } }
            MESTRE POST /api/campanhas/{campanhaId}/calendario/avanco | { "dias": 1 }
            MESTRE POST /api/campanhas/{campanhaId}/calendario/notas | { "data": { "ano": 1, "mes": 1, "dia": 1 }, "texto": "Feira" }
            MESTRE PUT /api/campanhas/{campanhaId}/calendario/notas/{notaId} | { "data": { "ano": 1, "mes": 1, "dia": 1 }, "texto": "Feira" }
            MESTRE DELETE /api/campanhas/{campanhaId}/calendario/notas/{notaId}
            MESTRE GET /api/campanhas/{campanhaId}/encontros
            MESTRE POST /api/campanhas/{campanhaId}/encontros | { "nome": "Emboscada", "criaturas": [{ "codigo": "goblin", "quantidade": 1 }] }
            MESTRE POST /api/campanhas/{campanhaId}/encontros/avaliar | [{ "codigo": "goblin", "quantidade": 1 }]
            MESTRE PUT /api/campanhas/{campanhaId}/encontros/{encontroId} | { "nome": "Emboscada", "criaturas": [{ "codigo": "goblin", "quantidade": 1 }] }
            MESTRE POST /api/campanhas/{campanhaId}/combate/monstros | { "codigo": "goblin", "quantidade": 1 }
            MESTRE POST /api/campanhas/{campanhaId}/combate/rolar-iniciativa
            MESTRE POST /api/campanhas/{campanhaId}/combate/proximo-turno
            MESTRE GET /api/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/monstro
            MESTRE PUT /api/campanhas/{campanhaId}/combate/combatentes/{combatenteId} | { "pvAtual": 3 }
            MESTRE PUT /api/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/condicoes/{condicao} | { "rodadas": 2 }
            MESTRE DELETE /api/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/condicoes/{condicao}
            MESTRE POST /api/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/habilidades/{posicao}/rolar | {}
            MESTRE POST /api/campanhas/{campanhaId}/combate/dano | { "alvos": [{ "combatenteId": {combatenteId} }], "danos": [{ "valor": 1 }] }
            MESTRE POST /api/campanhas/{campanhaId}/combate/desfazer
            MESTRE POST /api/campanhas/{campanhaId}/combate | { "incluirGrupo": false }
            MESTRE POST /api/campanhas/{campanhaId}/handouts | { "titulo": "Carta", "texto": "" }
            MESTRE PUT /api/campanhas/{campanhaId}/handouts/{handoutId} | { "titulo": "Carta", "texto": "" }
            MESTRE PUT /api/campanhas/{campanhaId}/handouts/{handoutId}/imagem | PNG
            MESTRE GET /api/campanhas/{campanhaId}/handouts/{handoutId}/imagem
            MESTRE DELETE /api/campanhas/{campanhaId}/handouts/{handoutId}/imagem
            MESTRE POST /api/campanhas/{campanhaId}/handouts/{handoutId}/revelar
            MESTRE POST /api/campanhas/{campanhaId}/handouts/{handoutId}/esconder
            MESTRE POST /api/campanhas/{campanhaId}/lojas | { "nome": "Ferraria", "aberta": true, "compraPor": 50 }
            MESTRE PUT /api/campanhas/{campanhaId}/lojas/{lojaId} | { "nome": "Ferraria", "aberta": true, "compraPor": 50 }
            MESTRE PUT /api/campanhas/{campanhaId}/lojas/{lojaId}/itens | { "codigo": "corda-de-canhamo" , "preco": { "quantidade": 1, "moeda": "PO" } }
            MESTRE POST /api/campanhas/{campanhaId}/lojas/{lojaId}/itens/grupo | { "grupo": "ARMA" }
            MESTRE PUT /api/campanhas/{campanhaId}/mapa/imagem | PNG
            MESTRE DELETE /api/campanhas/{campanhaId}/mapa/imagem
            MESTRE PUT /api/campanhas/{campanhaId}/mapa/grade | { "largura": 20, "altura": 15 }
            MESTRE PUT /api/campanhas/{campanhaId}/mapa/nevoa | { "ligada": false }
            MESTRE PUT /api/campanhas/{campanhaId}/mapa/fichas/{fichaId} | { "x": 5, "y": 5 }
            MESTRE DELETE /api/campanhas/{campanhaId}/mapa/fichas/{fichaId}
            MESTRE POST /api/campanhas/{campanhaId}/sessoes | { "titulo": "Sessão 1" }
            MESTRE PUT /api/campanhas/{campanhaId}/sessoes/{sessaoId} | { "titulo": "Sessão 1" }
            MESTRE GET /api/campanhas/{campanhaId}/sessoes/{sessaoId}/rascunho
            MESTRE POST /api/campanhas/{campanhaId}/bau/colocar | { "po": 5 }
            MESTRE POST /api/campanhas/{campanhaId}/bau/tirar | { "po": 1 }
            MESTRE POST /api/campanhas/{campanhaId}/bau/dividir
            MESTRE POST /api/campanhas/{campanhaId}/tesouros | { "descricao": "Baú", "entregas": [{ "membroId": {membroId}, "po": 1 }] }
            MESTRE POST /api/campanhas/{campanhaId}/tesouros/sortear | { "valorEmPo": 10 }
            MESTRE POST /api/campanhas/{campanhaId}/tesouros/recompensas | { "membros": [{membroId}], "xp": 10 }
            MESTRE POST /api/campanhas/{campanhaId}/wiki | { "tipo": "NPC", "titulo": "Sildar" }
            MESTRE PUT /api/campanhas/{campanhaId}/wiki/{entradaId} | { "tipo": "NPC", "titulo": "Sildar" }

            MESTRE GET /api/op/campanhas/{campanhaId}/escudo
            MESTRE GET /api/op/campanhas/{campanhaId}/membros/{membroId}/agente
            MESTRE POST /api/op/campanhas/{campanhaId}/recompensas | { "membros": [{membroId}], "passos": 1 }
            MESTRE GET /api/op/campanhas/{campanhaId}/ameacas
            MESTRE GET /api/op/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/ameaca
            MESTRE POST /api/op/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/acoes/{posicao}/rolar | {}
            MESTRE POST /api/op/campanhas/{campanhaId}/combate/combatentes/{combatenteId}/presenca | {}
            MESTRE POST /api/op/campanhas/{campanhaId}/combate/dano | { "alvos": [{ "combatenteId": {combatenteId} }], "danos": [{ "valor": 1 }] }

            MESTRE DELETE /api/campanhas/{campanhaId}/wiki/{entradaId}
            MESTRE DELETE /api/campanhas/{campanhaId}/sessoes/{sessaoId}
            MESTRE DELETE /api/campanhas/{campanhaId}/lojas/{lojaId}/itens/{itemId}
            MESTRE DELETE /api/campanhas/{campanhaId}/lojas/{lojaId}
            MESTRE DELETE /api/campanhas/{campanhaId}/handouts/{handoutId}
            MESTRE DELETE /api/campanhas/{campanhaId}/combate/combatentes/{combatenteId}
            MESTRE DELETE /api/campanhas/{campanhaId}/combate
            MESTRE DELETE /api/campanhas/{campanhaId}/encontros/{encontroId}
            MESTRE DELETE /api/campanhas/{campanhaId}/monstros/{monstroId}
            MESTRE DELETE /api/campanhas/{campanhaId}/conteudos/{conteudoId}
            DONO DELETE /api/conteudos/{id}/campanhas/{campanhaId}
            MEMBRO DELETE /api/campanhas/{id}/membros/{membroId}
            MESTRE DELETE /api/campanhas/{id}
            DONO DELETE /api/conteudos/{id}
            DONO DELETE /api/tabelas/{id}
            DONO DELETE /api/personagens/{id}
            """;

    private static final String ITEM = """
            { "nome": "Lâmina da Aurora", "dados": { "pesoEmLibras": 3, "arma": { "categoria": "MARCIAL",
              "aDistancia": false, "dano": "1d8", "tipoDeDano": "CORTANTE", "propriedades": [] } }, "efeitos": [] }
            """;
    private static final String MONSTRO = """
            { "nome": "Goblin Chefe", "tamanho": "Pequeno", "tipo": "Humanoide", "classeDeArmadura": 17, "pv": 21,
              "deslocamento": 30, "forca": 10, "destreza": 14, "constituicao": 10, "inteligencia": 10,
              "sabedoria": 8, "carisma": 10, "nd": "1", "acoes": "Cimitarra. +4, 1d6+2 cortante." }
            """;
    private static final String AMEACA = """
            { "nome": "Vulto", "dados": { "vd": 20, "tamanho": "MEDIO", "tipo": "CRIATURA", "defesa": 14, "pv": 30, "deslocamento": 9,
              "atributos": { "agilidade": 2, "forca": 1, "intelecto": 0, "presenca": 1, "vigor": 2 },
              "presenca": { "dt": 15, "dano": "2d6" }, "acoes": [{ "nome": "Garra", "dano": "1d8", "tipoDeDano": "CORTE" }] } }
            """;
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 0, 0, 0, 0};

    private record Rota(String quem, HttpMethod metodo, String caminho, String consulta, String corpo) {
        String nome() {
            return metodo + " " + caminho;
        }
    }

    /** Uma mesa completa e os ids do que há nela, pelo nome que têm nos caminhos. */
    private record Mesa(String mestre, String jogador, Map<String, String> ids) {
    }

    private static final Pattern LINHA = Pattern.compile("(\\w+) (\\w+) (\\S+)(?: (\\?\\S+))?(?: \\| (.+))?");

    private static final List<Rota> ROTAS = TABELA.lines().filter(l -> !l.isBlank()).map(l -> {
        Matcher m = LINHA.matcher(l.strip());
        assertThat(m.matches()).as(l).isTrue();
        return new Rota(m.group(1), HttpMethod.valueOf(m.group(2)), m.group(3), m.group(4) == null ? "" : m.group(4), m.group(5));
    }).toList();

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping registradas;

    private Mesa mesa;
    private Mesa outraMesa;

    @BeforeEach
    void duasMesas() throws Exception {
        mesa = montar("Marina", "Caio");
        outraMesa = montar("Vera", "Bento");
    }

    private Mesa montar(String nomeDoMestre, String nomeDoJogador) throws Exception {
        String mestre = novoJogador(nomeDoMestre);
        String jogador = novoJogador(nomeDoJogador);
        Map<String, String> ids = new HashMap<>();
        long personagem = criarPersonagem(jogador, ELARA);
        ids.put("personagemId", "" + personagem);
        var agente = postar("/api/op/agentes/prontos/ocultista", jogador, "{}").andExpect(status().isCreated());
        ids.put("agenteId", "" + ler(agente, "$.id"));
        ids.put("item", ler(agente, "$.escolhas.itens[0].id"));
        var campanha = criado(mestre, "/api/campanhas", "{ \"nome\": \"A Mina\" }");
        String c = "/api/campanhas/" + campanha.id();
        ids.put("campanhaId", campanha.id());
        ids.put("convite", banco.queryForObject("select codigo_convite from campanha where id = " + campanha.id(), String.class));
        postar("/api/convites/" + ids.get("convite"), jogador, "{ \"personagemId\": " + personagem + " }").andExpect(status().isOk());
        ids.put("membroId", ultimo("membro_campanha"));
        ids.put("conteudoId", criado(jogador, "/api/conteudos?tipo=ITEM", ITEM).id());
        trocar("/api/conteudos/" + ids.get("conteudoId") + "/campanhas/" + campanha.id(), jogador, null).andExpect(status().isOk());
        ids.put("tabelaId", criado(jogador, "/api/tabelas", "{ \"nome\": \"Clima\", \"texto\": \"Sol\" }").id());
        ids.put("anotacaoId", criado(jogador, "/api/personagens/" + personagem + "/diario", "{ \"titulo\": \"Segredo\" }").id());
        ids.put("monstroId", criado(mestre, c + "/monstros", MONSTRO).id());
        ids.put("encontroId", criado(mestre, c + "/encontros",
                "{ \"nome\": \"Emboscada\", \"criaturas\": [{ \"codigo\": \"goblin\", \"quantidade\": 1 }] }").id());
        ids.put("sessaoId", criado(mestre, c + "/sessoes", "{ \"titulo\": \"Sessão 1\" }").id());
        ids.put("entradaId", criado(mestre, c + "/wiki", "{ \"tipo\": \"NPC\", \"titulo\": \"O traidor\" }").id());
        ids.put("handoutId", criado(mestre, c + "/handouts", "{ \"titulo\": \"Carta\" }").id());
        postar(c + "/lojas", mestre, "{ \"nome\": \"Ferraria\", \"aberta\": true, \"compraPor\": 50 }").andExpect(status().is2xxSuccessful());
        ids.put("lojaId", ultimo("loja"));
        trocar(c + "/lojas/" + ids.get("lojaId") + "/itens", mestre, "{ \"codigo\": \"tocha\" }").andExpect(status().isOk());
        ids.put("itemId", ultimo("loja_item"));
        trocar(c + "/calendario", mestre, """
                { "meses": [{ "nome": "Um", "dias": 30 }], "semana": ["A", "B"], "hoje": { "ano": 1, "mes": 1, "dia": 1 } }
                """).andExpect(status().isOk());
        postar(c + "/calendario/notas", mestre, "{ \"data\": { \"ano\": 1, \"mes\": 1, \"dia\": 1 }, \"texto\": \"A traição\" }")
                .andExpect(status().is2xxSuccessful());
        ids.put("notaId", ultimo("calendario_nota"));
        postar(c + "/combate", mestre, "{ \"encontroId\": " + ids.get("encontroId") + ", \"incluirGrupo\": true }").andExpect(status().is2xxSuccessful());
        ids.put("combatenteId", banco.queryForObject("select max(id) from combatente where personagem_id is null", String.class));
        // Um monstro: escondido, porque a névoa está ligada
        trocar(c + "/mapa/nevoa", mestre, "{ \"ligada\": true }").andExpect(status().isOk());
        postar(c + "/mapa/fichas", mestre, "{ \"combatenteId\": " + ids.get("combatenteId") + " }").andExpect(status().is2xxSuccessful());
        ids.put("fichaId", ultimo("mapa_ficha"));
        doOp(mestre, jogador, ids);
        return new Mesa(mestre, jogador, ids);
    }

    /** A campanha do OP dos mesmos dois, com uma ameaça no combate. Os ids dela começam com "op:". */
    private void doOp(String mestre, String jogador, Map<String, String> ids) throws Exception {
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"O Farol\", \"sistema\": \"OP\" }").andExpect(status().isCreated());
        String c = "/api/campanhas/" + ler(criada, "$.id");
        ids.put("op:campanhaId", "" + ler(criada, "$.id"));
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), jogador, "{ \"personagemId\": " + ids.get("agenteId") + " }")
                .andExpect(status().isOk());
        ids.put("op:membroId", ultimo("membro_campanha"));
        String ameaca = criado(mestre, "/api/conteudos?tipo=AMEACA", AMEACA).id();
        postar(c + "/combate", mestre, "{ \"incluirGrupo\": true }").andExpect(status().is2xxSuccessful());
        postar(c + "/combate/monstros", mestre, "{ \"monstroId\": " + ameaca + ", \"quantidade\": 1 }").andExpect(status().isOk());
        ids.put("op:combatenteId", ultimo("combatente"));
    }

    private record Criado(String id) {
    }

    private Criado criado(String token, String url, String corpo) throws Exception {
        return new Criado("" + ler(postar(url, token, corpo).andExpect(status().is2xxSuccessful()), "$.id"));
    }

    private String ultimo(String tabela) {
        return banco.queryForObject("select max(id) from " + tabela, String.class);
    }

    @Test
    @DisplayName("Toda rota da API está na tabela, e a tabela não tem rota que não existe")
    void nenhumaRotaDeFora() {
        Set<String> daApi = registradas.getHandlerMethods().entrySet().stream()
                .filter(e -> e.getValue().getBeanType().getPackageName().startsWith("br.com.flyrpg"))
                .flatMap(e -> e.getKey().getMethodsCondition().getMethods().stream()
                        .flatMap(m -> e.getKey().getPatternValues().stream().map(p -> m + " " + p)))
                .collect(Collectors.toCollection(TreeSet::new));
        assertThat(ROTAS.stream().map(Rota::nome)).doesNotHaveDuplicates().containsExactlyInAnyOrderElementsOf(daApi);
    }

    @Test
    @DisplayName("Sem login, só o que é público")
    void semLogin() throws Exception {
        assertThat(percorrer(ROTAS, null, mesa.ids(),
                (rota, codigo) -> rota.quem().equals("TODOS") ? codigo < 400 : codigo == 401)).isEmpty();
    }

    @Test
    @DisplayName("Quem é de fora não vê nem muda nada de outra pessoa nem de outra mesa")
    void deFora() throws Exception {
        assertThat(percorrer(deAlguem(), outraMesa.mestre(), mesa.ids(), QuemPodeOQueTest::barrado)).isEmpty();
    }

    @Test
    @DisplayName("O mestre não abre o que é só do jogador, e o jogador não faz o que é só do mestre")
    void papeis() throws Exception {
        List<String> erros = new ArrayList<>(percorrer(so("DONO"), mesa.mestre(), mesa.ids(), QuemPodeOQueTest::barrado));
        erros.addAll(percorrer(so("MESTRE"), mesa.jogador(), mesa.ids(), QuemPodeOQueTest::barrado));
        assertThat(erros).isEmpty();
    }

    @Test
    @DisplayName("Pôr o id de outra mesa no caminho da minha não abre o que é dela")
    void idsTrocados() throws Exception {
        Map<String, String> trocados = new HashMap<>(mesa.ids());
        trocados.put("campanhaId", outraMesa.ids().get("campanhaId"));
        trocados.put("op:campanhaId", outraMesa.ids().get("op:campanhaId"));
        trocados.put("personagemId", outraMesa.ids().get("personagemId"));
        List<Rota> comDoisIds = deAlguem().stream()
                .filter(r -> (r.caminho() + r.corpo()).matches(".*\\{(?!id|campanhaId|personagemId|codigo|condicao|posicao)\\w+}.*")).toList();
        assertThat(comDoisIds).hasSizeGreaterThan(30);
        List<String> erros = new ArrayList<>();
        for (Rota rota : comDoisIds) {
            String quem = rota.quem().equals("MESTRE") ? outraMesa.mestre() : outraMesa.jogador();
            // Nos tesouros, quem não é da mesa é uma regra quebrada (422), e nada é entregue
            erros.addAll(percorrer(List.of(rota), quem, trocados,
                    (r, codigo) -> barrado(r, codigo) || codigo == 422 && (r.caminho().contains("/tesouros") || r.caminho().contains("/recompensas"))));
        }
        assertThat(erros).isEmpty();
    }

    @Test
    @DisplayName("Quem tem direito passa: prova que os pedidos da tabela são válidos e os testes acima não passam à toa")
    void quemPode() throws Exception {
        List<String> erros = new ArrayList<>();
        for (Rota rota : ROTAS) {
            String quem = rota.quem().equals("MESTRE") ? mesa.mestre() : mesa.jogador();
            // 422 é a regra do jogo recusando, e 403 com "errada" é a senha: os dois já passaram pela conferência de quem é
            erros.addAll(percorrer(List.of(rota), quem, mesa.ids(), (r, codigo) -> codigo < 400 || codigo == 422
                    || codigo == 403 && r.corpo() != null && r.corpo().contains("errada")));
        }
        assertThat(erros).isEmpty();
    }

    private static boolean barrado(Rota rota, int codigo) {
        return codigo == 403 || codigo == 404;
    }

    private static List<Rota> so(String quem) {
        return ROTAS.stream().filter(r -> r.quem().equals(quem)).toList();
    }

    private static List<Rota> deAlguem() {
        return ROTAS.stream().filter(r -> !Set.of("TODOS", "LOGADO").contains(r.quem())).toList();
    }

    private interface Esperado {
        boolean serve(Rota rota, int codigo);
    }

    /** @return as rotas que responderam outra coisa, com a resposta */
    private List<String> percorrer(List<Rota> rotas, String token, Map<String, String> ids, Esperado esperado) throws Exception {
        List<String> erros = new ArrayList<>();
        for (Rota rota : rotas) {
            Map<String, String> daqui = new HashMap<>(ids);
            daqui.put("id", ids.get(rota.caminho().startsWith("/api/personagens") ? "personagemId"
                    : rota.caminho().startsWith("/api/conteudos") ? "conteudoId"
                    : rota.caminho().startsWith("/api/tabelas") ? "tabelaId" : "campanhaId"));
            if (rota.caminho().startsWith("/api/op/campanhas")) {
                ids.forEach((nome, id) -> {
                    if (nome.startsWith("op:")) {
                        daqui.put(nome.substring(3), id);
                    }
                });
            }
            daqui.put("tipo", rota.caminho().startsWith("/api/op") ? "PISTA" : "TAVERNA");
            daqui.put("condicao", "CAIDO");
            daqui.put("posicao", "0");
            daqui.put("pericia", "INICIATIVA");
            daqui.put("atributo", "FORCA");
            daqui.put("ritual", "eletrocussao");
            daqui.put("codigo", rota.caminho().contains("convites") ? ids.get("convite")
                    : rota.caminho().contains("agentes/prontos") ? "ocultista"
                    : rota.caminho().contains("prontos") ? "guerreiro"
                    : rota.caminho().contains("equipamento-inicial") ? "guerreiro"
                    : rota.caminho().contains("magias") ? "misseis-magicos" : rota.caminho().contains("ataques") ? "desarmado" : "tocha");
            var pedido = request(rota.metodo(), preencher(rota.caminho(), daqui) + rota.consulta());
            if (token != null) {
                pedido.header("Authorization", "Bearer " + token);
            }
            if ("PNG".equals(rota.corpo())) {
                pedido.contentType("image/png").content(PNG);
            } else if (rota.corpo() != null) {
                pedido.contentType("application/json").content(switch (rota.corpo()) {
                    case "ITEM" -> ITEM;
                    case "MONSTRO" -> MONSTRO;
                    case "THORIN" -> THORIN;
                    default -> preencher(rota.corpo(), daqui);
                });
            }
            var resposta = api.perform(pedido).andReturn().getResponse();
            if (!esperado.serve(rota, resposta.getStatus())) {
                erros.add(rota.quem() + " " + rota.nome() + " -> " + resposta.getStatus() + " "
                        + resposta.getContentAsString().substring(0, Math.min(160, resposta.getContentAsString().length())));
            }
        }
        return erros;
    }

    private static String preencher(String texto, Map<String, String> ids) {
        return Pattern.compile("\\{(\\w+)}").matcher(texto).replaceAll(m -> {
            assertThat(ids).as("falta o valor de " + m.group()).containsKey(m.group(1));
            return ids.get(m.group(1));
        });
    }
}
