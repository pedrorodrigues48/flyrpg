# FlyRPG

Portal para jogadores e mestres de RPG de mesa, do preparo da sessão até a mesa ao vivo. Começa com D&D 5e (SRD 5.1) e foi pensado para aceitar outros sistemas depois.

> Em construção. A Etapa A (lado do jogador) está sendo feita agora: as regras do jogo já estão prontas e testadas; a API vem em seguida.

## O que já funciona

Regras do D&D 5e em Java puro, cada uma coberta por testes JUnit:

- **Criação de personagem**: 9 raças, 12 classes, atributos por valores padrão, compra de pontos ou rolagem 4d6
- **Ficha que calcula sozinha**: modificadores, perícias, salvaguardas, CA, PV, iniciativa, deslocamento
- **Subir de nível**: XP, PV pela média ou rolagem, aumento de atributo, características de cada classe
- **Inventário**: itens do SRD, moedas com troco, peso em kg ou lb, capacidade de carga
- **Magias**: espaços de magia, preparadas e conhecidas, rituais, concentração
- **Rolador de dados**: `2d6+3`, vantagem e desvantagem

## Planejado

| Etapa | O quê |
|---|---|
| A · Jogador | API REST com login, ficha, inventário, magias, condições, descansos, diário |
| B · Mestre | Campanhas, sessões, bestiário, construtor de encontros, iniciativa, wiki da campanha |
| C · Mesa ao vivo | Sala da sessão em tempo real (WebSocket): rolagens, chat e iniciativa para todos |
| D · Ecossistema | Compêndio do SRD, conteúdo próprio (homebrew), outros sistemas, PDF da ficha |

A arquitetura está em [docs/arquitetura.md](docs/arquitetura.md).

## Stack

Java 21 · Spring Boot 4 · Spring Data JPA · Spring Security (JWT) · PostgreSQL 18 · Flyway · Swagger (springdoc) · JUnit 5 + Testcontainers.
Próximos passos: WebSocket, deploy na AWS e interface em React + TypeScript.

## Rodando

Precisa do Java 21 e do Docker (o Maven vem junto, pelo wrapper).

```bash
./testar.cmd           # Windows: roda os testes e diz OK ou QUEBROU
./mvnw test            # Linux, macOS ou qualquer terminal
./mvnw spring-boot:run # sobe a API em http://localhost:8080 (e o PostgreSQL no Docker, sozinho)
```

Com a API no ar, a documentação interativa fica em http://localhost:8080/swagger-ui.html.
Os testes sobem um PostgreSQL de verdade no Docker (Testcontainers), igual ao de produção.

## Organização do código

```
src/main/java/br/com/flyrpg/
├── comum/                 segurança (JWT), erros da API, Swagger
├── conta/                 cadastro, login e token
├── dados/                 rolador de dados (independente do sistema de RPG)
└── regras/dnd5e/          regras do D&D 5e, sem framework nem banco
    └── srd/               catálogos do SRD 5.1: raças, classes, armaduras, itens, magias
```

As regras não dependem de Spring nem de banco de dados: guardam as escolhas do jogador e calculam o resto. Assim cada regra é testada sozinha, em milissegundos.

## Licença do código

O código do FlyRPG está sob a licença MIT: veja [LICENSE](LICENSE).

## Licença do conteúdo de jogo

This work includes material taken from the System Reference Document 5.1 ("SRD 5.1") by Wizards of the Coast LLC and available at https://dnd.wizards.com/resources/systems-reference-document. The SRD 5.1 is licensed under the Creative Commons Attribution 4.0 International License available at https://creativecommons.org/licenses/by/4.0/legalcode.

Os nomes de regras, magias e itens foram traduzidos para o português a partir do SRD 5.1. Nenhum conteúdo dos livros pagos é usado.
