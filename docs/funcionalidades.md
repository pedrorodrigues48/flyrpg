# Tudo o que o FlyRPG faz

A lista completa, etapa por etapa. O resumo está no [README](../README.md); como rodar, em [como-testar.md](como-testar.md).

As imagens usam contas e personagens inventados.

![A tela de entrar, com o mapa do FlyRPG](img/entrar.png)

![Depois de entrar, a pessoa escolhe o que vai jogar](img/sistemas.png)

![A ficha do Borin: PV, CA, iniciativa, roda de atributos, perícias e a bandeja de dados](img/ficha.png)

## As cinco etapas

| Etapa | O quê |
|---|---|
| A · Jogador | ✅ API REST e telas: login, ficha, inventário, magias, condições, descansos, diário, dados |
| B · Mestre | ✅ Campanhas, escudo do mestre, sessões, bestiário, encontros, iniciativa, wiki, tesouros, ferramentas |
| C · Mesa ao vivo | ✅ Sala em tempo real (WebSocket): rolagens, chat, iniciativa, handouts, agenda e mapa |
| D · Ecossistema | ✅ SRD completo, conteúdo próprio, multiclasse, mapa com névoa, lojas, PDF, conta e app |
| E · Outro sistema | ✅ Escolha do sistema, motor separado por sistema, agente, dados, conteúdo próprio e campanha do OP 1.3 |

O site ainda não está no ar.

## Etapa A · Jogador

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

![As magias da Elara: CD, ataque e o botão que conjura e rola](img/magias.png)

## Etapa B · Mestre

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

![A mesa vista pelo mestre: iniciativa, mapa, dados e conversa numa tela só](img/campanha-mestre.png)

## Etapa C · Mesa ao vivo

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
| ![O mapa inteiro, com a parte escondida mais escura](img/mapa.png) | ![Só a parte revelada](img/mapa-jogador.png) |

![A aba Mundo do jogador: a trilha das sessões e uma carta ainda lacrada](img/trilha.png)

![Os handouts do mestre: um ainda escondido e outro já revelado aos jogadores](img/handouts.png)

## Etapa D · Ecossistema

- **SRD 5.1 completo em português**: 319 magias, 334 monstros, armas, equipamentos e itens mágicos, com as subclasses e características das 12 classes
- **Conteúdo próprio**: magias, itens, monstros, raças, antecedentes, subclasses e talentos, criados no lugar onde se usa. Nasce privado e pode ser liberado para a campanha, com a aprovação do mestre
- **Jogar de verdade**: multiclasse, talentos, desfazer nível, dano com resistências, condições com prazo, registro do combate com desfazer
- **Mesa do mestre**: sorteio de tesouro, baú do grupo, lojas, tabelas aleatórias e calendário do mundo
- **Personagem**: 12 prontos, duplicar, exportar e importar arquivo, ficha em PDF
- **Conta**: trocar a senha (derruba os outros logins), limite de tentativas, baixar os próprios dados e apagar a conta
- **Celular e acessibilidade**: instala como app e abre a ficha sem internet (depois de publicado com HTTPS), dia e noite, três tamanhos de letra e atalhos de teclado

<img src="img/celular.png" alt="A ficha no celular" width="300">

## Etapa E · Outro sistema de RPG

Fora de um sistema o site é neutro; dentro, tudo tem a cara dele. O OP 1.3 é jogado com d20 e cinco atributos, e aqui ele é um dossiê: pasta parda, folhas datilografadas, foto presa com clipe.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="../frontend/src/sistemas/op/selo-branco.png">
  <img src="../frontend/src/sistemas/op/selo-preto.png" width="110" alt="Selo da licença: não oficial, não canônico">
</picture>

Este é um conteúdo não oficial, publicado sob a Licença da Comunidade de Ordem Paranormal.

Contém material gerado por inteligência artificial. Contém violência e terror.

![A ficha da Teresa: Vida, Sanidade, Esforço, o pentágono de atributos e as perícias](img/op-ficha.png)

- **Agente**: criação passo a passo, três prontos, ficha que calcula sozinha, inventário com carga e patente, rituais, subir de NEX e desfazer, PDF, duplicar, exportar e importar
- **Dados**: rola vários d20 e fica o maior ou o menor; a tela mostra todos
- **Conteúdo próprio**: origens, poderes, trilhas, rituais, armas, itens e ameaças, privados ou liberados para a campanha
- **Campanha**: iniciativa, dano com resistência, susto de ver a ameaça, turnos morrendo e enlouquecendo, escudo do mestre e NEX para o grupo
- **Quadro de pistas**: as sessões viram papéis com alfinete, ligados por um barbante, e os handouts chegam em envelopes pardos

![A mesa do mestre à noite: iniciativa, mapa com névoa, dados e conversa](img/op-mesa.png)

![O quadro de pistas do jogador, com a próxima sessão no papel amarelo](img/op-pistas.png)

<img src="img/op-celular.png" alt="A ficha da agente no celular, à noite" width="300">

Cada regra do OP 1.3 tem um teste e uma linha em [op-regras.md](op-regras.md), com as fontes e o que ainda falta conferir no livro.

## Com o que é feito

API: Java 21 · Spring Boot 4 · Spring Data JPA · Spring Security (JWT) · WebSocket · PostgreSQL 18 · Flyway · Swagger (springdoc) · JUnit + Testcontainers.

Telas: React 19 · TypeScript · Vite · React Router · CSS Modules · Vitest + Testing Library · Playwright · ESLint.
