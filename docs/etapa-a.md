# Etapa A · Jogador: progresso

Primeiro as regras do jogo (domínio puro, só JUnit). Depois a API em cima delas. Por fim, as telas no navegador.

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
- Dois itens próprios com o mesmo nome viram uma linha só, mesmo com pesos diferentes
- Grimório do Mago: hoje ele prepara direto da lista da classe, e ritual só das preparadas
- O resto das magias do SRD (do 4º ao 9º círculo e as menos usadas) entra no compêndio, na Etapa D
- Recuperação Arcana do Mago (recupera espaços no descanso curto, uma vez por dia)
- Duração das magias: a concentração só acaba por dano, condição, outra magia ou pelo botão; o tempo ainda não conta (nem as 8 horas do descanso longo)
- Amedrontado só deveria dar desvantagem enquanto a fonte do medo está à vista
- Guardar o XP do personagem: a regra (`Experiencia`) existe, mas a API sobe de nível sem conferir XP (serve pra mesa que sobe por marco)
- Trocar o nome do personagem pela API
- Comprar armadura: o catálogo de armaduras ainda não tem preço, então ela entra com "ganhar item"

## API (Spring Boot)

- [x] **Bloco 9 · Base da API**: Spring Boot, PostgreSQL no Docker, Flyway, login com JWT, Swagger
- [x] **Bloco 10 · Endpoints do jogador**: rolagens com histórico, personagem (com a rolagem de atributos feita no servidor), ficha, subir de nível, inventário (com a armadura vestida mudando a CA), magias, PV, condições e descansos, diário e o compêndio público do SRD
- [x] **Bloco 11 · Como testar**: [docs/como-testar.md](como-testar.md) (Swagger, Postman e `curl`) e a coleção [docs/postman/](postman/)

## Telas (React + TypeScript)

- [x] **Bloco 12 · Telas da Etapa A**: entrar e cadastrar, lista de personagens, criação passo a passo (valores padrão, compra de pontos e rolagem), ficha com rolagem por clique, subir de nível, PV e condições, inventário, magias, diário e a bandeja de dados com histórico. Testes no Vitest, conferidos pelo `./testar.cmd`; o passo a passo está em [docs/como-testar.md](como-testar.md)

## Exercícios guardados pro estudo

- Bloco 1: troque `Math.floorDiv(valor - 10, 2)` por `(valor - 10) / 2` em `Modificadores.java` e rode `./testar.cmd`. Por que só os valores ímpares abaixo de 10 quebram?
- Bloco 2: em `Rolador.java`, troque `primeiro >= segundo` por `primeiro <= segundo`. Quais testes acusam e por quê? E o que é a `FonteFixa`, e por que o teste não usa dado aleatório de verdade?
- Bloco 3: em `CompraDePontos.java`, troque o custo do 15 de `9` para `8`. Quais testes acusam? Depois, em `Racas.java`, tire o `SABEDORIA, 1` do Anão da Colina e veja quantos testes diferentes reclamam.
- Bloco 4: em `Armadura.java`, troque `Math.min(modificadorDeDestreza, 2)` por `modificadorDeDestreza`. Qual regra da armadura média quebrou? Depois apague o `Math.max(dados.nivel(), ...)` do PV em `CalculadoraDeFicha.java` e descubra qual personagem fica com PV negativo.
- Bloco 5: em `MetodoDePv.java`, troque `dadoDeVida / 2 + 1` por `dadoDeVida / 2`. Quantos testes quebram? Depois, em `Progressoes.java`, tire o `6` da lista de aumentos do Guerreiro e descubra quais testes percebem. Pergunta: por que aumentar CON no nível 4 dá 14 PV de uma vez, e não só 6 + 5?
- Bloco 6: em `Bolsa.java`, inverta a lista `DA_MAIOR_PRA_MENOR` (comece pelo PC). Qual teste acusa, e por que o jogador reclamaria? Depois, em `Carga.java`, troque `pesoEmLibras > capacidade` por `>=`. Pergunta: por que o FlyRPG guarda o peso em libras e só converte pra quilos na hora de mostrar?
- Bloco 7: em `Concentracao.java`, troque `Math.max(CD_MINIMA, dano / 2)` por `dano / 2`. Qual teste acusa e qual personagem sairia ganhando? Depois, em `TabelaDeEspacos.java`, troque `(nivel + 1) / 2` por `nivel / 2`. Pergunta: por que o Paladino de nível 3 deveria ter os mesmos espaços que um Mago de nível 2?
- Bloco 8: em `Condicoes.java`, no `combinar`, troque `if (vantagem == desvantagem)` por `if (!vantagem && !desvantagem)`. Qual teste acusa? Depois, em `PontosDeVida.java`, troque `sobra >= pvMaximo` por `sobra > pvMaximo`. Pergunta: por que o PV máximo não fica guardado dentro de `PontosDeVida`?
- Bloco 9: em `ContaService.java`, apague o `.filter(...)` que confere a senha e rode `./testar.cmd`. Qual teste acusa, e o que um invasor conseguiria? Depois, em `ConfiguracaoDeSeguranca.java`, troque `.anyRequest().authenticated()` por `.anyRequest().permitAll()`: qual teste quebra, e que resposta o `/api/contas/eu` passa a dar quando chega sem token? Pergunta: por que o banco guarda `senha_hash` e não a senha?
- Bloco 10: em `EstadoService.java`, apague a linha que aplica `Condicao.INCONSCIENTE` quando o PV chega a 0 e rode `./testar.cmd`. Quantos testes quebram, e por que um deles é de concentração? Depois, em `PersonagemService.java`, troque o `throw new ProibidoException(...)` por `return personagem;`. Qual teste acusa, e o que a Ana conseguiria fazer com o Thorin? Pergunta: por que a rolagem de atributos é feita no servidor e guardada, em vez de o jogador mandar os seis números?
- Bloco 12: em `frontend/src/dados/contexto.ts`, faça o `modoPara` devolver sempre o `modo` e rode `./testar.cmd`. Qual teste das telas acusa? Depois, em `Estado.tsx`, troque `concentracaoEncerrada.nome` por `concentracaoEncerrada.codigo`: o que o jogador passaria a ler? Pergunta: por que a tela não calcula a CA nem o PV, e só mostra o que a API devolve?
