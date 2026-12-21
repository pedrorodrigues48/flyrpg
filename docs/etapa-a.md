# Etapa A · Jogador: progresso

Primeiro as regras do jogo (domínio puro, só JUnit). Depois a API em cima delas.

## Regras do jogo (domínio)

- [x] **Bloco 1 · Fundação e atributos**: projeto Maven, `./testar.cmd`, modificador, bônus de proficiência
- [x] **Bloco 2 · Rolador de dados**: `2d6+3`, vantagem, desvantagem
- [x] **Bloco 3 · Criação de personagem**: raças, classes e antecedente do SRD; rolagem, compra de pontos, valores padrão
- [x] **Bloco 4 · Ficha que calcula sozinha**: perícias, salvaguardas, CA (com as armaduras do SRD), PV, iniciativa, percepção passiva, deslocamento
- [x] **Bloco 5 · Subir de nível**: XP, PV (média ou rolagem), proficiência, aumento de atributo, o que cada uma das 12 classes ganha
- [x] **Bloco 6 · Inventário**: peso, carga (com a regra variante opcional), moedas com troco, 40 itens do SRD. Peso mostrado em **kg** (padrão) ou **lb**, à escolha do jogador; por dentro fica em lb, como no SRD, com a conversão dos livros em português (1 lb = 0,5 kg)
- [x] **Bloco 7 · Magias**: espaços (completo, meio e pacto), CD e ataque, preparadas ou conhecidas, rituais, concentração, 46 magias do SRD
- [x] **Bloco 8 · Condições e descansos**: 14 condições e exaustão, PV atual e temporário, testes contra a morte, descanso curto e longo

## Ficou pra depois (anotado pra não esquecer)

- Escolher as perícias de Especialização do Ladino (níveis 1 e 6) e do Bardo (3 e 10): hoje a lista de ganhos avisa, mas ninguém pede a escolha
- Subclasses: por enquanto aparece só "Característica do Arquétipo Marcial" e afins
- Números que crescem com o nível (Ataque Furtivo, dado de Artes Marciais, usos de Fúria)
- Multiclasse e talentos no lugar do aumento de atributo (regras opcionais)
- Dano das armas (entra quando a ficha calcular ataques)
- Ligar a armadura vestida na ficha com a do inventário (no Bloco 10, quando houver banco)
- Dois itens próprios com o mesmo nome viram uma linha só, mesmo com pesos diferentes
- Grimório do Mago: hoje ele prepara direto da lista da classe, e ritual só das preparadas
- O resto das magias do SRD (do 4º ao 9º círculo e as menos usadas) entra no compêndio, na Etapa D
- Recuperação Arcana do Mago (recupera espaços no descanso curto, uma vez por dia)
- Amedrontado só deveria dar desvantagem enquanto a fonte do medo está à vista

## API (Spring Boot)

- [x] **Bloco 9 · Base da API**: Spring Boot, PostgreSQL no Docker, Flyway, login com JWT, Swagger
- [ ] **Bloco 10 · Endpoints do jogador**: personagem, ficha, inventário, magias, condições, rolagens, diário
- [ ] **Bloco 11 · Como testar**: guia de Postman e navegador

## Exercícios guardados pro estudo

- Bloco 1: troque `Math.floorDiv(valor - 10, 2)` por `(valor - 10) / 2` em `Modificadores.java` e rode `./testar.cmd`. Por que só os valores ímpares abaixo de 10 quebram?
- Bloco 2: em `Rolador.java`, troque `primeiro >= segundo` por `primeiro <= segundo`. Quais testes acusam e por quê? E o que é a `FonteFixa`, e por que o teste não usa dado aleatório de verdade?
- Bloco 3: em `CompraDePontos.java`, troque o custo do 15 de `9` para `8`. Quais testes acusam? Depois, em `Racas.java`, tire o `SABEDORIA, 1` do Anão da Colina e veja quantos testes diferentes reclamam.
- Bloco 4: em `Armadura.java`, troque `Math.min(modificadorDeDestreza, 2)` por `modificadorDeDestreza`. Qual regra da armadura média quebrou? Depois apague o `Math.max(dados.nivel(), ...)` do PV em `CalculadoraDeFicha.java` e descubra qual personagem fica com PV negativo.
- Bloco 5: em `MetodoDePv.java`, troque `dadoDeVida / 2 + 1` por `dadoDeVida / 2`. Quantos testes quebram? Depois, em `Progressoes.java`, tire o `6` da lista de aumentos do Guerreiro e descubra quais testes percebem. Pergunta: por que aumentar CON no nível 4 dá 14 PV de uma vez, e não só 6 + 5?
- Bloco 6: em `Bolsa.java`, inverta a lista `DA_MAIOR_PRA_MENOR` (comece pelo PC). Qual teste acusa, e por que o jogador reclamaria? Depois, em `Carga.java`, troque `pesoEmLibras > capacidade` por `>=`. Pergunta: por que o FlyRPG guarda o peso em libras e só converte pra quilos na hora de mostrar?
- Bloco 7: em `Concentracao.java`, troque `Math.max(CD_MINIMA, dano / 2)` por `dano / 2`. Qual teste acusa e qual personagem sairia ganhando? Depois, em `TabelaDeEspacos.java`, troque `(nivel + 1) / 2` por `nivel / 2`. Pergunta: por que o Paladino de nível 3 deveria ter os mesmos espaços que um Mago de nível 2?
- Bloco 8: em `Condicoes.java`, no `combinar`, troque `if (vantagem == desvantagem)` por `if (!vantagem && !desvantagem)`. Qual teste acusa? Depois, em `PontosDeVida.java`, troque `sobra >= pvMaximo` por `sobra > pvMaximo`. Pergunta: por que o PV máximo não fica guardado dentro de `PontosDeVida`?
- Bloco 9: em `ContaService.java`, apague o `.filter(...)` que confere a senha e rode `./testar.cmd`. Qual teste acusa, e o que um invasor conseguiria? Depois, em `ConfiguracaoDeSeguranca.java`, troque `.anyRequest().authenticated()` por `.anyRequest().permitAll()`: por que o teste `semTokenDevolve401` quebra, mas o `/api/contas/eu` também deixa de funcionar? Pergunta: por que o banco guarda `senha_hash` e não a senha?
