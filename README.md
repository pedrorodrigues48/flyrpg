# FlyRPG

Portal para jogadores e mestres de RPG de mesa, do preparo da sessão até a mesa ao vivo. Começa com D&D 5e (SRD 5.1) e foi pensado para aceitar outros sistemas depois.

> Em construção. A Etapa A (lado do jogador) está pronta: regras do jogo, API REST e as telas no navegador. A Etapa B (mestre) vem em seguida.

## O que já funciona

Uma API REST com login (JWT) em cima das regras do D&D 5e, que são Java puro. Cada regra tem testes JUnit, e cada endpoint tem testes contra um PostgreSQL de verdade:

- **Criação de personagem**: 9 raças, 12 classes, atributos por valores padrão, compra de pontos ou rolagem 4d6 (rolada no servidor)
- **Ficha que calcula sozinha**: modificadores, perícias, salvaguardas, CA (com a armadura vestida), PV, iniciativa, deslocamento
- **Subir de nível**: PV pela média ou rolagem, aumento de atributo, características de cada classe
- **Inventário**: itens do SRD e próprios, moedas com troco, peso em kg ou lb, capacidade de carga
- **Magias**: espaços de magia, preparadas e conhecidas, rituais, concentração (com a salvaguarda ao sofrer dano)
- **PV, condições e descansos**: PV temporários, testes contra a morte, 14 condições e exaustão, descanso curto e longo
- **Rolador de dados com histórico**: `2d6+3`, vantagem e desvantagem
- **Diário do personagem** e **compêndio do SRD** público

E as telas no navegador (React + TypeScript), que usam tudo isso: entrar, criar o personagem passo a passo, a ficha (clique numa perícia para rolar), PV e condições, inventário, magias, diário e a bandeja de dados com histórico. Funcionam no computador e no celular.

Como rodar e testar (navegador, Postman ou `curl`): [docs/como-testar.md](docs/como-testar.md).

## Planejado

| Etapa | O quê |
|---|---|
| A · Jogador | ✅ API REST e telas: login, ficha, inventário, magias, condições, descansos, diário, dados |
| B · Mestre | Campanhas, sessões, bestiário, construtor de encontros, iniciativa, wiki da campanha |
| C · Mesa ao vivo | Sala da sessão em tempo real (WebSocket): rolagens, chat e iniciativa para todos |
| D · Ecossistema | Compêndio do SRD, conteúdo próprio (homebrew), outros sistemas, PDF da ficha |

A arquitetura está em [docs/arquitetura.md](docs/arquitetura.md).

## Stack

API: Java 21 · Spring Boot 4 · Spring Data JPA · Spring Security (JWT) · PostgreSQL 18 · Flyway · Swagger (springdoc) · JUnit 5 + Testcontainers.

Telas: React 19 · TypeScript · Vite · React Router · CSS Modules · Vitest + Testing Library · ESLint.

Próximos passos: WebSocket e deploy na AWS.

## Rodando

Precisa do Java 21, do Docker e do Node.js 24 (o Maven vem junto, pelo wrapper). Na primeira vez, baixe as dependências das telas:

```bash
cd frontend && npm install && cd ..
```

Depois:

```bash
./testar.cmd           # Windows: roda os testes da API e das telas e diz OK ou QUEBROU
./rodar.cmd            # Windows: sobe a API e as telas e abre o navegador em http://localhost:5173
./mvnw test            # Linux, macOS ou qualquer terminal: testes da API
./mvnw clean spring-boot:run  # sobe a API em qualquer terminal
cd frontend && npm run dev    # sobe as telas em outro terminal
```

As telas ficam em http://localhost:5173 e a documentação interativa da API em http://localhost:8080/swagger-ui.html.
Os testes sobem um PostgreSQL de verdade no Docker (Testcontainers), igual ao de produção.

## Organização do código

```
frontend/src/
├── api/                   chamadas à API e os tipos das respostas
├── sessao/                login, token e rotas protegidas
├── dados/                 a bandeja de dados (rolar, vantagem, histórico)
├── paginas/               uma pasta por tela: acesso, criar, personagem (ficha, PV, inventário, magias, diário)
├── componentes/           moldura do site, carregando, mensagem de erro
├── estilo/                cores, fontes e o papel quadriculado
└── util/                  formatos (sinal, metros, moedas) e regras simples da tela

src/main/java/br/com/flyrpg/
├── comum/                 segurança (JWT), erros da API, Swagger
├── conta/                 cadastro, login e token
├── dados/                 rolador de dados e histórico de rolagens
├── personagem/            criação, ficha e subir de nível
├── inventario/            itens, moedas, carga e armadura vestida
├── magia/                 magias escolhidas, espaços e concentração
├── condicao/              PV, condições e descansos
├── diario/                anotações do personagem
├── compendio/             listas públicas do SRD
└── regras/dnd5e/          regras do D&D 5e, sem framework nem banco
    └── srd/               catálogos do SRD 5.1: raças, classes, armaduras, itens, magias
```

As regras não dependem de Spring nem de banco de dados: guardam as escolhas do jogador e calculam o resto. Assim cada regra é testada sozinha, em milissegundos. As telas não calculam regra nenhuma: mostram o que a API devolve.

## Licença do código

O código do FlyRPG está sob a licença MIT: veja [LICENSE](LICENSE).

## Licença do conteúdo de jogo

This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at https://dnd.wizards.com/resources/systems-reference-document. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License available at https://creativecommons.org/licenses/by/4.0/legalcode.

Os nomes de regras, magias e itens foram traduzidos para o português a partir do SRD 5.1. Nenhum conteúdo dos livros pagos é usado.
