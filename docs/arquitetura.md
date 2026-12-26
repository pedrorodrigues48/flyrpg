# Arquitetura do FlyRPG

> **Como ler:** um bloco por vez. Cada bloco tem um diagrama, poucas linhas e uma pergunta no fim.
> Marque o bloco quando conseguir responder a pergunta com suas palavras.

- [ ] Bloco 1 · Visão de cima
- [ ] Bloco 2 · As camadas
- [ ] Bloco 3 · Os módulos
- [ ] Bloco 4 · O motor de regras
- [ ] Bloco 5 · Papéis: jogador e mestre
- [ ] Bloco 6 · O banco de dados
- [ ] Bloco 7 · Uma requisição de ponta a ponta
- [ ] Bloco 8 · Tempo real (WebSocket)
- [ ] Bloco 9 · As pastas do código
- [ ] Bloco 10 · Deploy na AWS
- [ ] Bloco 11 · As 8 decisões (resumo)

---

## Bloco 1 · Visão de cima

```mermaid
flowchart LR
    J([Jogador]) --> WEB
    M([Mestre]) --> WEB
    WEB["Interface web<br/>React + TypeScript<br/>(frontend/)"] -->|"HTTP + JSON"| API
    WEB <-->|"WebSocket<br/>(mesa ao vivo)"| API
    SW["Swagger<br/>(testar no navegador)"] -->|"HTTP + JSON"| API
    API["API FlyRPG<br/>Java 21 + Spring Boot"] -->|"JPA / SQL"| DB[("PostgreSQL<br/>no Docker")]
    API -->|"imagens dos handouts"| ARQ[("Arquivos<br/>pasta local → S3")]
```

- **Tudo passa pela API.** A interface nunca fala direto com o banco.
- A interface React fica na pasta `frontend/` do mesmo repositório. Em desenvolvimento, o Vite (porta 5173) repassa tudo que começa com `/api` para a API (porta 8080).
- O **Swagger** continua servindo pra chamar a API direto, sem tela.
- **Um tipo de usuário, dois chapéus:** a mesma pessoa pode ser mestre numa campanha e jogadora em outra.

**Pergunta do bloco:** por que a interface não acessa o banco direto?

---

## Bloco 2 · As camadas

```mermaid
flowchart TB
    C["<b>Controller</b><br/>recebe a requisição, valida a entrada, devolve JSON"]
    S["<b>Service</b><br/>o caso de uso: quem pode, o que buscar, o que salvar"]
    D["<b>Domínio (regras do jogo)</b><br/>Java puro: sem Spring, sem banco<br/>ex.: modificador, CA, PV, rolagem"]
    R["<b>Repository</b><br/>Spring Data JPA: lê e grava"]
    B[("PostgreSQL")]
    C --> S
    S --> D
    S --> R
    R --> B
```

**Regra de ouro:** as setas só descem. O domínio não conhece ninguém.

| Camada | Pergunta que ela responde | Como testa |
|---|---|---|
| Controller | "Chegou certo? Devolvo o quê?" | teste de API (MockMvc) |
| Service | "Esse usuário pode? Qual o passo a passo?" | JUnit com repositório falso |
| **Domínio** | **"Qual é a regra do jogo?"** | **JUnit puro, em milissegundos** |
| Repository | "Como guardo e busco?" | teste com banco de verdade (depois) |

Três tipos de objeto, cada um com um trabalho:

```mermaid
flowchart LR
    JSON["JSON"] <--> DTO["<b>DTO</b><br/>o que entra e sai da API"]
    DTO <--> SV["Service"]
    SV <--> ENT["<b>Entidade</b><br/>o que fica salvo no banco"]
    SV --> DOM["<b>Domínio</b><br/>as contas"]
```

- Por que o domínio fica separado: **toda regra do jogo tem teste JUnit**. Se a regra dependesse do Spring ou do banco, cada teste seria lento e cheio de preparação.
- Por que DTO e entidade são diferentes: o banco guarda `senha_hash`, mas a API nunca devolve isso.

**Pergunta do bloco:** por que as regras do jogo ficam numa camada de Java puro, sem Spring e sem banco?

---

## Bloco 3 · Os módulos

Cada módulo é um **pacote Java** com seu próprio controller, service, entidades e repository.

```mermaid
flowchart TB
    subgraph BASE["Base · usada por todos"]
        conta["<b>conta</b><br/>cadastro, login, token"]
        regras["<b>regras</b><br/>motor do sistema (5e)"]
        dados["<b>dados</b><br/>rolador + histórico"]
        compendio["<b>compendio</b><br/>conteúdo do SRD"]
    end
    subgraph A["Etapa A · Jogador"]
        personagem["<b>personagem</b><br/>criação, ficha, nível"]
        inventario["<b>inventario</b><br/>peso, carga, moedas"]
        magia["<b>magia</b><br/>espaços, preparadas, concentração"]
        condicao["<b>condicao</b><br/>condições + descansos"]
        diario["<b>diario</b><br/>anotações"]
    end
    subgraph B["Etapa B · Mestre"]
        campanha["<b>campanha</b><br/>membros, convites"]
        sessao["<b>sessao</b><br/>agenda, resumo, notas"]
        encontro["<b>encontro</b><br/>dificuldade"]
        iniciativa["<b>iniciativa</b><br/>combate, turnos"]
        wiki["<b>wiki</b><br/>NPCs, lugares, linha do tempo"]
        tesouro["<b>tesouro</b><br/>recompensas"]
        ferramentas["<b>ferramentas</b><br/>tabelas, geradores"]
    end
    subgraph C["Etapa C · Mesa ao vivo"]
        mesa["<b>mesa</b><br/>sala: chat, rolagens, iniciativa"]
        handout["<b>handout</b><br/>revelar pistas"]
        agenda["<b>agenda</b><br/>disponibilidade"]
    end
    subgraph D["Etapa D · Ecossistema"]
        homebrew["<b>homebrew</b><br/>conteúdo próprio"]
        sistemas["<b>outros sistemas</b><br/>novos motores de regras"]
        exportacao["<b>exportacao</b><br/>ficha em PDF"]
    end
```

**Regra das dependências:** uma etapa só usa as anteriores. Nunca ao contrário.

```mermaid
flowchart LR
    D["Etapa D"] --> C["Etapa C"] --> B["Etapa B"] --> A["Etapa A"] --> BASE["Base"]
```

- O módulo `personagem` **não sabe** que campanha existe. É a `campanha` que aponta pro personagem.
- Assim a Etapa A fica pronta e testada sozinha, antes de existir qualquer coisa do mestre.

**Pergunta do bloco:** se o `personagem` dependesse da `campanha`, o que daria errado na Etapa A?

---

## Bloco 4 · O motor de regras

O FlyRPG começa só com D&D 5e, mas o resto do código não pode ficar amarrado ao 5e.

```mermaid
classDiagram
    class SistemaDeRegras {
        <<interface>>
        +codigo() String
        +validarCriacao(dados) Erros
        +calcularFicha(personagem) Ficha
        +subirNivel(personagem) Mudancas
    }
    class Dnd5e {
        +codigo() "dnd5e"
    }
    class OutroSistema {
        Etapa D
    }
    SistemaDeRegras <|.. Dnd5e
    SistemaDeRegras <|.. OutroSistema
    Dnd5e *-- Modificadores
    Dnd5e *-- Proficiencia
    Dnd5e *-- ClasseDeArmadura
    Dnd5e *-- PontosDeVida
    Dnd5e *-- Pericias
    Dnd5e *-- EspacosDeMagia
```

- Cada personagem tem uma coluna `sistema` (hoje sempre `"dnd5e"`).
- O service pergunta "qual motor cuida desse sistema?" e chama ele. Não sabe as contas.
- O `Dnd5e` é feito de peças pequenas (`Modificadores`, `Proficiencia`...). **Cada peça = uma regra = um teste.**
- No começo a interface tem uma implementação só. Tudo bem: ela existe pra não precisar reescrever tudo na Etapa D.

**Pergunta do bloco:** onde fica a conta "modificador = (valor − 10) ÷ 2, arredondado pra baixo", e quem chama ela?

---

## Bloco 5 · Papéis: jogador e mestre

O papel **não é do usuário**. É da relação entre o usuário e uma campanha.

```mermaid
flowchart LR
    A["Ana"] -->|"MESTRE"| C1["Campanha<br/>A Mina Perdida"]
    P["Pedro"] -->|"JOGADOR<br/>com o personagem Thorin"| C1
    P -->|"MESTRE"| C2["Campanha<br/>Ilhas de Sal"]
    A -->|"JOGADOR"| C2
```

Duas checagens, em lugares diferentes:

| Checagem | Pergunta | Onde | Se falhar |
|---|---|---|---|
| Autenticação | "Quem é você?" | Spring Security (filtro do token) | `401` |
| Autorização | "Você pode fazer isso **nesta campanha**?" | Service | `403` |

O que cada um pode:

| Ação | Dono do personagem | Mestre da campanha | Outro jogador da campanha |
|---|---|---|---|
| Editar a ficha | ✅ | ❌ | ❌ |
| Ver a ficha completa | ✅ | ✅ | ❌ (só nome e PV aproximado) |
| Notas privadas da sessão | ❌ | ✅ | ❌ |
| Editar a wiki | ❌ | ✅ | ❌ |
| Ler a wiki | só páginas visíveis | ✅ tudo | só páginas visíveis |
| Revelar handout | ❌ | ✅ | ❌ |
| Rolar na mesa | ✅ | ✅ (pode rolar escondido) | ✅ |
| Ver PV dos monstros | ❌ | ✅ | ❌ |
| Convidar jogadores | ❌ | ✅ | ❌ |

**Pergunta do bloco:** como o Pedro pode ser mestre e jogador ao mesmo tempo, sem conflito?

---

## Bloco 6 · O banco de dados

**Princípio:** o banco guarda **o que o jogador escolheu** e **o que muda durante o jogo**. Tudo que dá pra calcular, a gente calcula.

- Guardado: força 15, nível 3, PV atual 12, espada equipada.
- Calculado: modificador de força +2, proficiência +2, CA 16, PV máximo.

Assim a ficha nunca fica "dessincronizada".

### 6a · Conta e jogador (Etapa A)

```mermaid
erDiagram
    usuario ||--o{ personagem : "é dono de"
    usuario ||--o{ rolagem : faz
    personagem ||--o{ proficiencia : tem
    personagem ||--o{ item_inventario : carrega
    personagem ||--o{ magia_do_personagem : conhece
    personagem ||--o{ espaco_magia_usado : gasta
    personagem ||--o{ condicao_ativa : sofre
    personagem ||--o{ anotacao : escreve
    conteudo |o--o{ item_inventario : "vem de"
    conteudo ||--o{ magia_do_personagem : "é a magia"

    usuario {
        bigint id PK
        text email UK
        text senha_hash
        text nome
        timestamp criado_em
    }
    personagem {
        bigint id PK
        bigint dono_id FK
        text sistema "dnd5e"
        text nome
        text raca "código do compêndio"
        text classe "código do compêndio"
        text antecedente
        int nivel
        int xp
        int forca
        int destreza
        int constituicao
        int inteligencia
        int sabedoria
        int carisma
        int pv_base "dados de vida somados, sem CON"
        int pv_atual
        int pv_temporario
        int dados_vida_usados
        bigint concentrando_em FK "magia, ou nulo"
        int pc "cobre"
        int pp "prata"
        int pe "electro"
        int po "ouro"
        int pl "platina"
    }
    proficiencia {
        bigint id PK
        bigint personagem_id FK
        text tipo "PERICIA, SALVAGUARDA, ARMA..."
        text codigo "furtividade"
        text origem "classe, raça, antecedente"
        bool especialista
    }
    item_inventario {
        bigint id PK
        bigint personagem_id FK
        bigint conteudo_id FK "nulo = item livre"
        text nome
        int quantidade
        decimal peso_unitario
        bool equipado
    }
    magia_do_personagem {
        bigint id PK
        bigint personagem_id FK
        bigint conteudo_id FK
        bool preparada
    }
    espaco_magia_usado {
        bigint id PK
        bigint personagem_id FK
        int nivel_magia
        int usados "o total é calculado"
    }
    condicao_ativa {
        bigint id PK
        bigint personagem_id FK "ou nulo"
        bigint combatente_id FK "ou nulo"
        text condicao "ENVENENADO, CAIDO..."
        int nivel "só pra exaustão"
    }
    anotacao {
        bigint id PK
        bigint personagem_id FK
        text titulo
        text texto
        timestamp criado_em
    }
    rolagem {
        bigint id PK
        bigint usuario_id FK
        bigint personagem_id FK "ou nulo"
        bigint sessao_id FK "ou nulo"
        text expressao "1d20+5"
        text modo "NORMAL, VANTAGEM, DESVANTAGEM"
        jsonb resultados "[17, 4]"
        int total
        bool secreta
        timestamp criado_em
    }
```

- **Descansos não têm tabela:** um descanso só zera `espaco_magia_usado`, recupera `pv_atual` e `dados_vida_usados`.
- **CA não tem coluna:** vem da armadura `equipado = true` + destreza.

**Como ficou no código (Etapa A).** Ao construir, algumas tabelas mudaram um pouco. Os scripts em `src/main/resources/db/migration/` são a versão de verdade:

| No desenho | No código | Por quê |
|---|---|---|
| `proficiencia` (com tipo e origem) | `pericia_do_personagem` | Salvaguardas vêm da classe e são calculadas; só as perícias precisam ser guardadas |
| `item_inventario.conteudo_id` | `item_inventario.codigo` | O catálogo do SRD ainda está no código Java; a tabela `conteudo` chega na Etapa D |
| `item_inventario.equipado` | `personagem.armadura_vestida` e `com_escudo` | Assim o `personagem` calcula a CA sem depender do módulo `inventario` |
| `magia_do_personagem.conteudo_id` | `magia_do_personagem.magia` (código) | Mesmo motivo do inventário |
| `condicao_ativa.nivel` | `personagem.exaustao` | Só a exaustão tem nível; as outras condições são marcadas ou não |
| `personagem.xp` | (ainda não existe) | A API sobe de nível sem conferir XP; anotado em `docs/etapa-a.md` |
| (não tinha) | `rolagem_de_atributos` | Os 4d6 são rolados no servidor; a criação aponta pra rolagem, que só vale uma vez |

### 6b · Mestre (Etapa B)

```mermaid
erDiagram
    campanha ||--o{ membro_campanha : tem
    usuario ||--o{ membro_campanha : participa
    personagem |o--o{ membro_campanha : "joga com"
    campanha ||--o{ convite : gera
    campanha ||--o{ sessao : tem
    campanha ||--o{ encontro : prepara
    encontro ||--o{ encontro_monstro : tem
    conteudo ||--o{ encontro_monstro : "é o monstro"
    sessao ||--o{ combate : tem
    combate ||--o{ combatente : tem
    combatente ||--o{ condicao_ativa : sofre
    campanha ||--o{ wiki_pagina : tem
    campanha ||--o{ tesouro : distribui
    campanha |o--o{ tabela_aleatoria : tem

    campanha {
        bigint id PK
        text nome
        text descricao
        text sistema "dnd5e"
        timestamp criado_em
    }
    membro_campanha {
        bigint id PK
        bigint campanha_id FK
        bigint usuario_id FK
        text papel "MESTRE ou JOGADOR"
        bigint personagem_id FK "nulo pro mestre"
    }
    convite {
        bigint id PK
        bigint campanha_id FK
        text codigo UK
        timestamp expira_em
    }
    sessao {
        bigint id PK
        bigint campanha_id FK
        int numero
        timestamp data_hora
        text resumo "todos veem"
        text notas_mestre "só o mestre vê"
    }
    encontro {
        bigint id PK
        bigint campanha_id FK
        text nome
    }
    encontro_monstro {
        bigint id PK
        bigint encontro_id FK
        bigint conteudo_id FK
        int quantidade
    }
    combate {
        bigint id PK
        bigint sessao_id FK
        bigint encontro_id FK "ou nulo"
        int rodada
        int turno_atual
        bool ativo
    }
    combatente {
        bigint id PK
        bigint combate_id FK
        text nome
        int iniciativa
        int pv_atual
        int pv_maximo
        int ca
        bigint personagem_id FK "se for jogador"
        bigint conteudo_id FK "se for monstro"
    }
    wiki_pagina {
        bigint id PK
        bigint campanha_id FK
        text tipo "NPC, LUGAR, FACCAO, EVENTO"
        text titulo
        text texto
        text data_no_jogo "pra linha do tempo"
        bool visivel_jogadores
    }
    tesouro {
        bigint id PK
        bigint campanha_id FK
        bigint sessao_id FK "ou nulo"
        bigint conteudo_id FK "ou nulo"
        text descricao
        int quantidade
        bigint personagem_id FK "pra quem foi"
        bool entregue
    }
    tabela_aleatoria {
        bigint id PK
        bigint campanha_id FK "nulo = do sistema"
        text nome "Nomes de taverna"
        jsonb entradas
    }
```

- `membro_campanha` é a tabela do Bloco 5: **é aqui que mora o papel**.
- Quando um tesouro é entregue, o service cria um `item_inventario` no personagem.

### 6c · Mesa ao vivo e ecossistema (Etapas C e D)

```mermaid
erDiagram
    sessao ||--o{ mensagem_chat : tem
    usuario ||--o{ mensagem_chat : escreve
    campanha ||--o{ handout : tem
    campanha ||--o{ disponibilidade : tem
    usuario ||--o{ disponibilidade : marca
    usuario |o--o{ conteudo : "cria (homebrew)"

    mensagem_chat {
        bigint id PK
        bigint sessao_id FK
        bigint autor_id FK
        text texto
        timestamp criado_em
    }
    handout {
        bigint id PK
        bigint campanha_id FK
        text titulo
        text arquivo_url
        text texto
        timestamp revelado_em "nulo = escondido"
    }
    disponibilidade {
        bigint id PK
        bigint campanha_id FK
        bigint usuario_id FK
        timestamp inicio
        timestamp fim
    }
    conteudo {
        bigint id PK
        text sistema "dnd5e"
        text tipo "RACA, CLASSE, MAGIA, ITEM, MONSTRO..."
        text codigo "bola-de-fogo"
        text nome
        jsonb dados "o resto, no formato do tipo"
        text origem "SRD ou HOMEBREW"
        bigint autor_id FK "nulo se SRD"
    }
```

- **`conteudo` é uma tabela só pra tudo do compêndio.** Uma magia e um monstro têm campos bem diferentes, então o que é específico vai em `dados` (JSON).
- Na Etapa D ela nasceu com mais colunas que o desenho acima (dono, fonte, `efeitos`, `apagado_em`) e com a tabela `conteudo_na_campanha`, que diz onde foi liberado. Detalhes em `docs/etapa-d.md`.
- Vantagem: a mesma tabela serve o SRD, o homebrew e outros sistemas.
- Custo: o banco não confere o JSON. **Quem confere é o domínio** (com teste).
- O mapa (Etapa C, "depois") ganha tabela quando chegar a vez dele.

**Pergunta do bloco:** por que não existe coluna `modificador_forca` nem `ca` na tabela `personagem`?

---

## Bloco 7 · Uma requisição de ponta a ponta

Exemplo: o Pedro abre a ficha do Thorin (personagem 42).

```mermaid
sequenceDiagram
    autonumber
    actor J as Pedro
    participant F as Filtro de segurança
    participant C as PersonagemController
    participant S as FichaService
    participant R as PersonagemRepository
    participant DB as PostgreSQL
    participant M as Dnd5e (domínio)

    J->>F: GET /api/personagens/42/ficha + token
    F->>F: token válido? de quem é?
    F->>C: usuário logado = Pedro
    C->>S: fichaDe(42, Pedro)
    S->>R: findById(42)
    R->>DB: SELECT * FROM personagem WHERE id = 42
    DB-->>R: a linha
    R-->>S: Personagem (entidade)
    S->>S: Pedro é dono ou mestre dele?
    S->>M: calcularFicha(personagem)
    M-->>S: Ficha (modificadores, CA, PV...)
    S-->>C: FichaDTO
    C-->>J: 200 OK + JSON
```

Quando dá errado, cada camada devolve um código:

| Onde parou | Motivo | Resposta |
|---|---|---|
| Filtro (passo 2) | sem token ou token inválido | `401 Unauthorized` |
| Service (passo 8) | personagem 42 não existe | `404 Not Found` |
| Service (passo 9) | Pedro não é dono nem mestre | `403 Forbidden` |
| Controller (passo 4) | dados de entrada inválidos (num POST) | `400 Bad Request` |

**Pergunta do bloco:** em que passo entra a regra do jogo, e por que ela vem *depois* do banco?

---

## Bloco 8 · Tempo real (WebSocket)

HTTP é pergunta e resposta: o servidor só fala quando alguém pergunta.
WebSocket é um **canal aberto**: o servidor empurra a novidade pra todo mundo.

```mermaid
sequenceDiagram
    actor J as Pedro
    participant W as MesaController (WebSocket)
    participant D as RoladorService
    participant DB as PostgreSQL
    actor T as Todos na sala 7

    Note over J,T: todos assinaram o canal /topic/sessao/7 ao entrar
    J->>W: /app/sessao/7/rolar · 1d20+5 com vantagem
    W->>D: rolar(1d20+5, VANTAGEM)
    D->>D: domínio rola 2d20, fica com o maior
    D->>DB: salva a rolagem
    W-->>T: publica em /topic/sessao/7 · Pedro tirou 22
```

- Usa **STOMP** em cima do WebSocket: um jeito padrão de ter "canais" (tópicos).
- O mesmo serve pra chat, iniciativa e handout revelado.
- **Rolagem secreta do mestre:** vai pra um canal só dele (`/user/queue/...`), não pro tópico da sala.
- O token do login também é conferido quando o WebSocket conecta.

**Como ficou no código.** Sem STOMP: uma conexão por campanha (`/ws/mesa`), em que só o servidor fala. O jogador rola com um `POST` comum, e o aviso diz só o que mudou ("rolagem", "mapa", "combate"). Cada tela busca de novo o que pode ver, então nenhum segredo passa pelo socket. Está em [MesaHandler.java](../src/main/java/br/com/flyrpg/mesa/MesaHandler.java).

**Pergunta do bloco:** por que a rolagem na mesa usa WebSocket e não um `POST` comum?

---

## Bloco 9 · As pastas do código

Pacote por funcionalidade: tudo de um módulo fica junto.

```text
flyrpg/
├── testar.cmd                  ← roda os testes: OK ou QUEBROU
├── rodar.cmd                   ← sobe a API limpa em localhost:8080
├── pom.xml                     ← dependências (Maven)
├── docker-compose.yml          ← sobe o PostgreSQL
├── docs/
│   ├── arquitetura.md
│   ├── missoes.md
│   └── ideias.md
└── src/
    ├── main/
    │   ├── java/br/com/flyrpg/
    │   │   ├── FlyRpgApplication.java
    │   │   ├── comum/          ← segurança, erros, configuração
    │   │   ├── regras/
    │   │   │   ├── SistemaDeRegras.java
    │   │   │   └── dnd5e/      ← domínio puro (Modificadores, Proficiencia...)
    │   │   ├── conta/
    │   │   │   ├── ContaController.java
    │   │   │   ├── ContaService.java
    │   │   │   ├── Usuario.java            ← entidade
    │   │   │   ├── UsuarioRepository.java
    │   │   │   └── dto/
    │   │   ├── personagem/     ← mesmo formato
    │   │   ├── dados/
    │   │   ├── campanha/
    │   │   ├── mesa/
    │   │   └── ...
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/   ← scripts que criam as tabelas (Flyway)
    └── test/java/br/com/flyrpg/  ← espelho do main
```

**Como ficou no código.** O desenho acima é o plano do começo. Hoje as pastas são estas:

```
frontend/src/
├── api/                   chamadas à API e os tipos das respostas
├── sessao/                login, token e rotas protegidas
├── dados/                 a bandeja de dados (rolar, vantagem, histórico)
├── mesa/                  a conexão da mesa ao vivo (WebSocket) e quem está na mesa
├── sistemas/              o que cada sistema mostra do seu jeito: emblema, carta, dados, endereços
├── paginas/               uma pasta por tela: acesso, criar, personagem, campanha (escudo, iniciativa, chat, mapa...) e op
├── componentes/           moldura do site, painel do compêndio, carregando, mensagem de erro
├── styles/                design system: tokens, temas por sistema de RPG (dnd5e, op, flyrpg), componentes
├── tema/                  troca do tema pelo sistema da campanha
└── util/                  formatos, busca sem acento, divisão de tesouro, redução de imagem

src/main/java/br/com/flyrpg/
├── comum/                 segurança (JWT), erros da API, Swagger, o evento da mesa ao vivo
├── conta/                 cadastro, login e token
├── dados/                 rolador de dados e histórico de rolagens
├── personagem/ criacao/ nivel/   a ficha, os personagens prontos, multiclasse e subir de nível
├── inventario/ ataque/    itens, moedas, carga, o que está em uso e os ataques
├── magia/                 magias escolhidas, espaços e concentração
├── condicao/              PV, condições e descansos
├── diario/ retrato/       anotações e retrato do personagem
├── campanha/              campanhas, convites, membros e o escudo do mestre
├── sessao/ bestiario/ encontro/ combate/ wiki/ tesouro/ ferramentas/   o lado do mestre
├── mesa/                  WebSocket da mesa ao vivo: sala, entrada com token e avisos
├── chat/ handout/ agenda/ mapa/                                         a mesa ao vivo
├── tabela/ calendario/ loja/     tabelas aleatórias, calendário do mundo e lojas
├── conteudo/ caracteristica/ saber/     SRD e conteúdo próprio, características, idiomas e ferramentas
├── compendio/             listas públicas do SRD
├── sistema/               o que o portal pergunta a cada sistema de RPG, e nada além disso
├── op/                    agente, rolagens, ameaças e combate do OP
└── regras/                regras do jogo, sem framework nem banco
    ├── dnd5e/srd/         catálogos do SRD 5.1: raças, classes, armaduras, itens, magias, monstros
    └── op/                regras do OP; os catálogos ficam em resources/op
```

As regras não dependem de Spring nem de banco de dados: guardam as escolhas do jogador e calculam o resto. Assim cada regra é testada sozinha, em milissegundos. As telas não calculam regra nenhuma: mostram o que a API devolve.

**Pergunta do bloco:** se amanhã você for mexer em inventário, em quantas pastas vai precisar abrir arquivos?

---

## Bloco 10 · Deploy na AWS

Só no fim. Os detalhes são decididos na missão de deploy.

```mermaid
flowchart LR
    PC["Seu PC<br/>git push"] --> GH["GitHub"]
    GH -->|"GitHub Actions:<br/>roda os testes e<br/>gera a imagem Docker"| EC2
    U([Usuários]) -->|"HTTPS"| EC2["EC2<br/>API em Docker"]
    U -->|"site React"| CF["S3 + CloudFront"]
    EC2 --> RDS[("RDS<br/>PostgreSQL")]
    EC2 --> S3[("S3<br/>imagens dos handouts")]
```

Três ambientes, mesmo código, configuração diferente (perfis do Spring):

| Perfil | Banco | Pra quê |
|---|---|---|
| `local` | PostgreSQL no Docker do seu PC | desenvolver |
| `teste` | nenhum (domínio) ou banco temporário | `./testar.cmd` |
| `prod` | RDS na AWS | usuários de verdade |

**Pergunta do bloco:** o que impede um código quebrado de chegar na AWS?

---

## Bloco 11 · As 8 decisões (resumo)

1. **Domínio em Java puro**: regra do jogo testada em milissegundos.
2. **As setas só descem**: Controller → Service → Domínio / Repository.
3. **Pacote por funcionalidade**: cada módulo num lugar só.
4. **Etapa nova só usa as anteriores**: a Etapa A fica pronta sozinha.
5. **Guardar escolhas, calcular o resto**: a ficha nunca dessincroniza.
6. **O papel mora na campanha**, não no usuário.
7. **Uma tabela `conteudo` com JSON**: serve SRD, homebrew e outros sistemas.
8. **Login com token (JWT)**: funciona igual pra React, celular e WebSocket.

---

## Glossário rápido

| Termo | Em uma frase |
|---|---|
| Entidade | Classe Java que vira uma tabela do banco (`@Entity`). |
| DTO | Classe que define o JSON que entra ou sai da API. |
| Repository | Interface que o Spring Data transforma em consultas SQL. |
| JWT | Um "crachá" assinado que o cliente manda em toda requisição. |
| WebSocket / STOMP | Canal aberto entre cliente e servidor, com tópicos. |
| JSONB | Coluna do PostgreSQL que guarda JSON e permite buscar dentro dele. |
| Flyway | Roda scripts SQL numerados pra criar e evoluir as tabelas. |
| Perfil (Spring) | Conjunto de configurações por ambiente: `local`, `teste`, `prod`. |
