# FlyRPG

Portal para jogadores e mestres de RPG de mesa, do preparo da sessão até a mesa ao vivo. Joga D&D 5e (SRD 5.1) e o OP, um RPG de investigação paranormal, cada um com as próprias regras e a própria cara.

> As cinco etapas estão construídas, com API e telas: A (jogador), B (mestre), C (mesa ao vivo), D (ecossistema) e E (outro sistema de RPG). Falta hospedar.

![A tela de entrar, com o mapa do FlyRPG](docs/img/entrar.png)

![Depois de entrar, a pessoa escolhe o que vai jogar](docs/img/sistemas.png)

![A ficha do Borin: PV, CA, iniciativa, roda de atributos, perícias e a bandeja de dados](docs/img/ficha.png)

## O que já funciona

Uma API REST com login (JWT) em cima das regras do D&D 5e, que são Java puro. Cada regra tem testes JUnit, e cada endpoint tem testes contra um PostgreSQL de verdade:

- **Criação de personagem**: 9 raças, 12 classes, atributos por valores padrão, compra de pontos ou rolagem 4d6 (rolada no servidor)
- **Ficha que calcula sozinha**: modificadores, perícias, salvaguardas, CA (com a armadura vestida), PV, iniciativa, deslocamento
- **Subir de nível**: PV pela média ou rolagem, aumento de atributo, características de cada classe
- **Inventário**: itens do SRD e próprios, moedas com troco, peso em kg ou lb, capacidade de carga
- **Magias**: as 319 do SRD com descrição em português e as próprias; conjurar rola ataque, dano ou cura e mostra a CD; espaços de magia, preparadas e conhecidas, rituais, concentração (com a salvaguarda ao sofrer dano)
- **PV, condições e descansos**: PV temporários, testes contra a morte, 14 condições e exaustão, descanso curto e longo
- **Rolador de dados com histórico**: `2d6+3`, vantagem e desvantagem
- **Ataques**: as 37 armas do SRD e as próprias, bônus e dano calculados, um clique rola os dois, com crítico e vantagem vinda das condições
- **Diário do personagem** e **compêndio do SRD** público

E as telas no navegador (React + TypeScript), que usam tudo isso: entrar, criar o personagem passo a passo, a ficha (clique numa perícia para rolar), PV e condições, inventário, magias, diário e a bandeja de dados com histórico. Funcionam no computador e no celular.

![As magias da Elara: CD, ataque e o botão que conjura e rola](docs/img/magias.png)

### Etapa B · Mestre

- **Campanhas**: criar, convidar por link, papéis de mestre e jogador, cartões dos personagens (só o mestre vê o PV exato)
- **Escudo do Mestre**: PV, CA, percepção passiva, CD de magia e condições do grupo numa tela só, com a ficha de cada um em leitura
- **Sessões**: uma trilha com cada sessão até o X da próxima, resumo para a mesa e notas privadas do mestre
- **Bestiário**: os 334 monstros do SRD 5.1 em português, com ações, defesas e sentidos, e monstros próprios (do zero ou duplicando um do SRD), busca sem acento
- **Construtor de encontros**: a dificuldade (fácil, baixa, moderada, alta) muda conforme o grupo
- **Rastreador de iniciativa**: PV e condições dos monstros; o mestre rola as ações deles e aplica o dano com resistência, imunidade e vulnerabilidade; o jogador só vê a faixa ("Ferido"), nunca o número
- **Wiki da campanha**: NPCs, lugares, facções e linha do tempo, com revelar/esconder e notas do mestre
- **Tesouros**: o mestre entrega moedas e itens e o inventário dos jogadores já recebe
- **Ferramentas rápidas**: geradores (nomes, tavernas, ganchos de aventura) e tabelas de consulta
- **Compêndio** em painel lateral, com busca instantânea, em qualquer tela

![A mesa vista pelo mestre: iniciativa, mapa, dados e conversa numa tela só](docs/img/campanha-mestre.png)

### Etapa C · Mesa ao vivo

Uma conexão WebSocket por campanha (`/ws/mesa`) avisa o que mudou; cada tela busca de novo o que é dela. Assim um jogador nunca recebe pelo socket o que só o mestre pode ver (rolagem secreta, notas privadas, PV dos monstros). Se a conexão cair, as telas voltam a buscar de tempos em tempos.

- **Sala da mesa**: quem está conectado agora
- **Rolagens, iniciativa e sessões** aparecendo na hora para todos
- **Chat** da mesa, na mesma lista das rolagens
- **Handouts**: cartas, pistas e imagens que o mestre revela (e esconde) na hora; o jogador recebe a carta lacrada e abre com um clique
- **Agenda**: cada um marca quando pode jogar e a mesa vê os melhores horários
- **Mapa**: imagem de fundo, grade, régua, monstros do combate e névoa; o mestre move tudo, cada jogador só o próprio personagem

A névoa é cortada no servidor: o que está escondido nunca chega ao navegador do jogador. À esquerda, o mestre; à direita, o jogador.

| Mestre | Jogador |
|---|---|
| ![O mapa inteiro, com a parte escondida mais escura](docs/img/mapa.png) | ![Só a parte revelada](docs/img/mapa-jogador.png) |

![A aba Mundo do jogador: a trilha das sessões e uma carta ainda lacrada](docs/img/trilha.png)

![Os handouts do mestre: um ainda escondido e outro já revelado aos jogadores](docs/img/handouts.png)

### Etapa D · Ecossistema

- **SRD 5.1 completo em português**: 319 magias, 334 monstros, armas, equipamentos e itens mágicos, com as subclasses e características das 12 classes
- **Conteúdo próprio**: magias, itens, monstros, raças, antecedentes, subclasses e talentos, criados no lugar onde se usa. Nasce privado e pode ser liberado para a campanha, com a aprovação do mestre
- **Jogar de verdade**: multiclasse, talentos, desfazer nível, dano com resistências, condições com prazo, registro do combate com desfazer
- **Mesa do mestre**: sorteio de tesouro, baú do grupo, lojas, tabelas aleatórias e calendário do mundo
- **Personagem**: 12 prontos, duplicar, exportar e importar arquivo, ficha em PDF
- **Conta**: trocar a senha (derruba os outros logins), limite de tentativas, baixar os próprios dados e apagar a conta
- **Celular e acessibilidade**: instala como app e abre a ficha sem internet (depois de publicado com HTTPS), dia e noite, três tamanhos de letra e atalhos de teclado

<img src="docs/img/celular.png" alt="A ficha no celular" width="300">

### Etapa E · Outro sistema de RPG

Fora de um sistema o site é neutro; dentro, tudo tem a cara dele. O OP é jogado com d20 e cinco atributos, e aqui ele é um dossiê: pasta parda, folhas datilografadas, foto presa com clipe.

![A ficha da Teresa: Vida, Sanidade, Esforço, o pentágono de atributos e as perícias](docs/img/op-ficha.png)

- **Agente**: criação passo a passo, três prontos, ficha que calcula sozinha, inventário com carga e patente, rituais, subir de NEX e desfazer, PDF, duplicar, exportar e importar
- **Dados**: rola vários d20 e fica o maior ou o menor; a tela mostra todos
- **Conteúdo próprio**: origens, poderes, trilhas, rituais, armas, itens e ameaças, privados ou liberados para a campanha
- **Campanha**: iniciativa, dano com resistência, susto de ver a ameaça, turnos morrendo e enlouquecendo, escudo do mestre e NEX para o grupo
- **Quadro de pistas**: as sessões viram papéis com alfinete, ligados por um barbante, e os handouts chegam em envelopes pardos

![A mesa do mestre à noite: iniciativa, mapa com névoa, dados e conversa](docs/img/op-mesa.png)

![O quadro de pistas do jogador, com a próxima sessão no papel amarelo](docs/img/op-pistas.png)

<img src="docs/img/op-celular.png" alt="A ficha da agente no celular, à noite" width="300">

Cada regra do OP tem um teste e uma linha em [docs/op-regras.md](docs/op-regras.md), com as fontes e o que ainda falta conferir no livro.

Como rodar e testar (navegador, Postman ou `curl`): [docs/como-testar.md](docs/como-testar.md).

## Etapas

| Etapa | O quê |
|---|---|
| A · Jogador | ✅ API REST e telas: login, ficha, inventário, magias, condições, descansos, diário, dados |
| B · Mestre | ✅ Campanhas, escudo do mestre, sessões, bestiário, encontros, iniciativa, wiki, tesouros, ferramentas |
| C · Mesa ao vivo | ✅ Sala em tempo real (WebSocket): rolagens, chat, iniciativa, handouts, agenda e mapa |
| D · Ecossistema | ✅ SRD completo, conteúdo próprio, multiclasse, mapa com névoa, lojas, PDF, conta e app |
| E · Outro sistema | ✅ Escolha do sistema, motor separado por sistema, agente, dados, conteúdo próprio e campanha do OP |
| Depois | Hospedagem |

A arquitetura está em [docs/arquitetura.md](docs/arquitetura.md).

## Stack

API: Java 21 · Spring Boot 4 · Spring Data JPA · Spring Security (JWT) · WebSocket · PostgreSQL 18 · Flyway · Swagger (springdoc) · JUnit + Testcontainers.

Telas: React 19 · TypeScript · Vite · React Router · CSS Modules · Vitest + Testing Library · Playwright · ESLint.

Mesa ao vivo: WebSocket (Spring). Próximo passo da infraestrutura: deploy na AWS.

## Rodando

Precisa do Java 21, do Docker e do Node.js 24 (o Maven vem junto, pelo wrapper). Na primeira vez, baixe as dependências das telas:

```bash
cd frontend && npm install && cd ..
```

Segredos (opcional para desenvolver): copie `.env.example` para `.env`. Sem `FLYRPG_TOKEN_SEGREDO`, a API sorteia a chave dos logins a cada vez que sobe.

Depois:

```bash
./testar.cmd           # Windows: roda os testes da API e das telas e diz OK ou QUEBROU
./ponta-a-ponta.cmd    # Windows: testa no navegador (Edge), com um banco só para isso
./rodar.cmd            # Windows: sobe a API e as telas e abre o navegador em http://localhost:5173
./mvnw test            # Linux, macOS ou qualquer terminal: testes da API
./mvnw clean spring-boot:run  # sobe a API em qualquer terminal
cd frontend && npm run dev    # sobe as telas em outro terminal
```

As telas ficam em http://localhost:5173 e a documentação interativa da API em http://localhost:8080/swagger-ui.html.
As imagens deste README usam contas e personagens inventados.
Os testes sobem um PostgreSQL de verdade no Docker (Testcontainers), igual ao de produção.

## Organização do código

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

## Licença do código

O código do FlyRPG está sob a licença MIT: veja [LICENSE](LICENSE).

## Licença do conteúdo de jogo

This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at https://dnd.wizards.com/resources/systems-reference-document. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License available at https://creativecommons.org/licenses/by/4.0/legalcode.

This work includes material from the System Reference Document 5.2 ("SRD 5.2") by Wizards of the Coast LLC, available at https://www.dndbeyond.com/srd. The SRD 5.2 is licensed under the Creative Commons Attribution 4.0 International License, available at https://creativecommons.org/licenses/by/4.0/legalcode. Dele vem só a tabela de orçamento de XP dos encontros.

Os dados do SRD 5.1 vêm do [5e-database](https://github.com/5e-bits/5e-database), com licença MIT ([cópia](scripts/srd/LICENCA-5e-database.md)).

Os nomes de regras, magias e itens foram traduzidos para o português a partir do SRD 5.1. Nenhum conteúdo dos livros pagos é usado.

O OP é conteúdo de comunidade, não oficial, sob uma licença gratuita: o selo e o aviso dela aparecem no portal, dentro do sistema. As descrições foram escritas para o FlyRPG, sem texto dos livros. O que a licença pede e onde está: [docs/etapa-e.md](docs/etapa-e.md).
