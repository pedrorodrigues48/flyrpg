# Etapa A · Jogador: progresso

Primeiro as regras do jogo (domínio puro, só JUnit). Depois a API em cima delas.

## Regras do jogo (domínio)

- [x] **Bloco 1 · Fundação e atributos**: projeto Maven, `./testar.cmd`, modificador, bônus de proficiência
- [x] **Bloco 2 · Rolador de dados**: `2d6+3`, vantagem, desvantagem
- [x] **Bloco 3 · Criação de personagem**: raças, classes e antecedente do SRD; rolagem, compra de pontos, valores padrão
- [x] **Bloco 4 · Ficha que calcula sozinha**: perícias, salvaguardas, CA (com as armaduras do SRD), PV, iniciativa, percepção passiva, deslocamento
- [ ] **Bloco 5 · Subir de nível**: PV, proficiência, aumento de atributo, o que a classe ganha
- [ ] **Bloco 6 · Inventário**: peso, carga, moedas
- [ ] **Bloco 7 · Magias**: espaços de magia, preparadas, concentração
- [ ] **Bloco 8 · Condições e descansos**: curto e longo

## API (Spring Boot)

- [ ] **Bloco 9 · Base da API**: Spring Boot, PostgreSQL no Docker, Flyway, login, Swagger ⚠️ downloads grandes
- [ ] **Bloco 10 · Endpoints do jogador**: personagem, ficha, inventário, magias, condições, rolagens, diário
- [ ] **Bloco 11 · Como testar**: guia de Postman e navegador

## Exercícios guardados pro estudo

- Bloco 1: troque `Math.floorDiv(valor - 10, 2)` por `(valor - 10) / 2` em `Modificadores.java` e rode `./testar.cmd`. Por que só os valores ímpares abaixo de 10 quebram?
- Bloco 2: em `Rolador.java`, troque `primeiro >= segundo` por `primeiro <= segundo`. Quais testes acusam e por quê? E o que é a `FonteFixa`, e por que o teste não usa dado aleatório de verdade?
- Bloco 3: em `CompraDePontos.java`, troque o custo do 15 de `9` para `8`. Quais testes acusam? Depois, em `Racas.java`, tire o `SABEDORIA, 1` do Anão da Colina e veja quantos testes diferentes reclamam.
- Bloco 4: em `Armadura.java`, troque `Math.min(modificadorDeDestreza, 2)` por `modificadorDeDestreza`. Qual regra da armadura média quebrou? Depois apague o `Math.max(dados.nivel(), ...)` do PV em `CalculadoraDeFicha.java` e descubra qual personagem fica com PV negativo.
