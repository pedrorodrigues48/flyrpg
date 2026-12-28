# Regras do OP 1.3

A referência é a **1ª edição, na versão 1.3**, de dezembro de 2024.

Cada regra que o motor do OP usa, com o número e de onde ele veio. A caixa é para o Pedro marcar com o livro aberto.

- **Confirmado**: pelo menos duas fontes públicas dizem o mesmo número.
- **A conferir**: só uma fonte diz, ou elas discordam. São os que mais precisam do livro.

A maior parte das descrições de classes, origens, poderes, trilhas, condições e itens comuns são textos do livro básico, sob a [Open Game License 1.0a](licencas/OGL-1.0a.txt), copiados por [`scripts/op/textos.mjs`](../scripts/op/textos.mjs). Os demais são resumos do FlyRPG, fora da OGL: rituais, poderes e itens paranormais e o que mais a página "Licenças e créditos" lista. O script mantém esses resumos e mostra a lista deles.

## Onde mudar um número

- As regras: [`regras/op`](../src/main/java/br/com/flyrpg/regras/op). As que faltam conferir e valem para todos ficam juntas em [`AConferir.java`](../src/main/java/br/com/flyrpg/regras/op/AConferir.java).
- Origens, poderes, trilhas, rituais, armas e itens: [`resources/op`](../src/main/resources/op), um arquivo por tipo, uma linha por coisa.
- Cada regra tem um teste em [`regras/op`](../src/test/java/br/com/flyrpg/regras/op). Mudou o número, o teste acusa.

## Fontes

| Sigla | O que é |
|---|---|
| CQ | Guias do site caixinhaquantica.com |
| HR | Artigos do site helprpg.com.br |
| CX | Guia de ficha do site codexretro.com.br |
| FV | Código aberto do sistema para Foundry VTT, de SouOWendel, no GitHub |
| DO | Código aberto do op-dossie, de ULTRINH4, no GitHub |
| GR | Código aberto de um grimório de rituais, no GitHub |
| NE | Código aberto do New-Era, de Chacal0902, no GitHub |
| RA | Registro de atualizações da 1.3, por resumo público |

São 112 regras, 43 delas a conferir.

## Atributos e testes

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Todos os atributos começam em 1, com pontos para distribuir. | 1 em cada, 4 pontos | CX, HR | confirmado | [ ] conferi no livro |
| Na criação, nenhum atributo passa do máximo. | 3 | CX, HR | confirmado | [ ] conferi no livro |
| Um atributo pode baixar a 0 e devolver um ponto. | um só, +1 ponto | CX, HR | confirmado | [ ] conferi no livro |
| O atributo aumenta em alguns NEX. | +1 em 20%, 50%, 80% e 95% | CQ, DO | confirmado | [ ] conferi no livro |
| Depois da criação, o atributo também tem um máximo. | 5 | só CQ | **a conferir** | [ ] conferi no livro |
| No teste, rola tantos d20 quanto o atributo e fica o maior. | atributo × d20 | CQ, HR | confirmado | [ ] conferi no livro |
| Com atributo 0, rola dois e fica o menor. | 2d20, o menor | CQ, HR, DO | confirmado | [ ] conferi no livro |
| Se as penalidades deixam menos de um dado, rola mais dados e fica o menor. | 2 mais o que faltou | DO, NE | confirmado | [ ] conferi no livro |

## Perícias

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Quantas existem, e quantas só funcionam com treino. | 28; 10 só com treino | CQ, DO | confirmado | [ ] conferi no livro |
| Cada grau de treino soma um bônus. | +0, +5, +10, +15 | CQ, HR | confirmado | [ ] conferi no livro |
| Veterano e expert só a partir de um NEX. | 35% e 70% | só CQ | **a conferir** | [ ] conferi no livro |
| Quantas o combatente treina, além da origem. | Luta ou Pontaria, Fortitude ou Reflexos, e 1 + Intelecto | CQ, HR | confirmado | [ ] conferi no livro |
| Quantas o especialista treina. | 7 + Intelecto | CQ, HR | confirmado | [ ] conferi no livro |
| Quantas o ocultista treina. | Ocultismo, Vontade e 3 + Intelecto | CQ, HR | confirmado | [ ] conferi no livro |
| A origem treina mais duas. | 2 | CQ, HR | confirmado | [ ] conferi no livro |
| Se a origem e a classe dão a mesma perícia, escolhe outra no lugar. | 1 livre por repetida | decisão nossa | **a conferir** | [ ] conferi no livro |
| Nos NEX 35% e 70%, algumas perícias sobem um grau. | combatente 2, especialista 5, ocultista 3, mais Intelecto | só CQ | **a conferir** | [ ] conferi no livro |
| Aumentar o Intelecto treina mais uma perícia. | 1 por ponto | só HR | **a conferir** | [ ] conferi no livro |

## Vida, esforço e sanidade

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| PV no começo, mais Vigor. | 20, 16, 12 | CQ, CX, FV, DO | confirmado | [ ] conferi no livro |
| PV a cada NEX, mais Vigor. | 4, 3, 2 | CQ, CX, FV, DO | confirmado | [ ] conferi no livro |
| PE no começo e a cada NEX, mais Presença. | 2, 3, 4 | CQ, CX, FV, DO | confirmado | [ ] conferi no livro |
| Sanidade no começo. | 12, 16, 20 | CQ, CX, FV, DO | confirmado | [ ] conferi no livro |
| Sanidade a cada NEX. | 3, 4, 5 | CQ, CX, FV, DO | confirmado | [ ] conferi no livro |
| Aumentar Vigor ou Presença vale também para os NEX passados. | retroativo | HR, CQ | confirmado | [ ] conferi no livro |
| Transcender troca a Sanidade daquele NEX por um poder paranormal. | 0 de Sanidade no passo | CQ, HR | confirmado | [ ] conferi no livro |
| O limite de PE por turno é o número do passo. | 1 no 5%, 20 no 99% | CQ, CX, FV, DO | confirmado | [ ] conferi no livro |
| O custo mínimo de uma habilidade pode passar do limite de PE do turno. | uma vez por turno | HR, CX | confirmado | [ ] conferi no livro |

## Morrendo e enlouquecendo

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| A 0 PV a pessoa cai e fica morrendo. | 0 PV | CQ, HR, NE | confirmado | [ ] conferi no livro |
| Começar turnos morrendo, na mesma cena, mata. | 3 turnos | CQ, HR, NE | confirmado | [ ] conferi no livro |
| Medicina tira de morrendo. | DT 20 | CQ, HR, NE | confirmado | [ ] conferi no livro |
| Cada socorro na mesma cena fica mais difícil. | +5 na DT | só NE dá o número; CQ diz "mais difícil" | **a conferir** | [ ] conferi no livro |
| A 0 de Sanidade fica enlouquecendo, com os mesmos turnos. | 3 turnos | CQ, NE | confirmado | [ ] conferi no livro |
| Diplomacia acalma quem enlouquece. | DT 20 | só CQ | **a conferir** | [ ] conferi no livro |
| Machucado e perturbado são da metade para baixo. | metade | DO, NE | confirmado | [ ] conferi no livro |

## Defesa

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Defesa é uma base mais Agilidade e proteção. | 10 + Agilidade | CQ, HR | confirmado | [ ] conferi no livro |
| Proteção leve e pesada. | +5 e +10 | DO, FV | confirmado | [ ] conferi no livro |
| Escudo. | +2 | DO, FV | confirmado | [ ] conferi no livro |
| Quem sabe Reflexos esquiva: soma o bônus dele na Defesa. | Defesa + Reflexos | CQ, FV | confirmado | [ ] conferi no livro |
| Quem sabe Fortitude bloqueia: resiste ao dano corpo a corpo. | bônus de Fortitude | FV, NE | confirmado | [ ] conferi no livro |
| A proteção pesada atrapalha Acrobacia, Crime e Furtividade. | −5 | só DO | **a conferir** | [ ] conferi no livro |
| Usar proteção sem saber tira dados de Força e Agilidade. | −2 dados | só DO | **a conferir** | [ ] conferi no livro |
| O escudo conta como proteção pesada para quem não sabe usar. | −2 dados | DO, FV | confirmado | [ ] conferi no livro |
| A proteção pesada resiste a corte, impacto, perfuração e bala. Está só escrito no item. | 2 | só DO | **a conferir** | [ ] conferi no livro |
| O escudo ocupa espaços. | 2 (outra fonte diz 1) | DO e FV discordam | **a conferir** | [ ] conferi no livro |

## Ataque e dano

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Corpo a corpo usa Luta e soma Força no dano. | Força | CQ, HR | confirmado | [ ] conferi no livro |
| Tiro usa Pontaria e não soma atributo; arremesso soma Força. | Pontaria | CQ, HR | confirmado | [ ] conferi no livro |
| Arma ágil pode usar Agilidade no lugar de Força, no ataque e no dano. | a maior entre as duas | só HR | **a conferir** | [ ] conferi no livro |
| Arma automática pode dar rajada. Ainda não está no site. | −1 dado no ataque, +1 dado de dano | só HR | **a conferir** | [ ] conferi no livro |
| Atirar além do alcance, até o dobro. O mestre aplica na hora. | −1 dado | só HR | **a conferir** | [ ] conferi no livro |
| O ataque acerta igualando ou passando a Defesa. | maior ou igual | CQ, FV | confirmado | [ ] conferi no livro |
| No crítico, só os dados da arma multiplicam. | margem 20 e ×2, se a arma não disser outra | HR, DO | confirmado | [ ] conferi no livro |
| Atacar com arma que não sabe usar. | −2 dados | HR, DO | confirmado | [ ] conferi no livro |
| Golpe desarmado. | 1d3, não letal | só HR | **a conferir** | [ ] conferi no livro |
| Alcance curto, médio, longo e extremo. | 9, 18, 36 e 90 m | só HR | **a conferir** | [ ] conferi no livro |
| Tipo de dano do florete. | corte (outra fonte diz impacto) | HR e FV discordam | **a conferir** | [ ] conferi no livro |
| Categoria do foguete. | I (outra fonte diz 0) | HR e FV discordam | **a conferir** | [ ] conferi no livro |
| O arco composto soma Força no dano. Ainda não está no site. | Força | só FV | **a conferir** | [ ] conferi no livro |
| Quantas cenas dura cada munição. | balas curtas 2, outras 1, flechas a missão | só FV | **a conferir** | [ ] conferi no livro |
| Ataque Especial do combatente. | 2, 3, 4 ou 5 PE por +5, +10, +15 ou +20 | CQ, DO | confirmado | [ ] conferi no livro |
| Perito do especialista. | 2, 3, 4 ou 5 PE por +1d6, +1d8, +1d10 ou +1d12 | CQ, DO | confirmado | [ ] conferi no livro |

## Ameaças no combate

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| O dano mental num agente sai da Sanidade, não dos PV. | tudo | decisão nossa | **a conferir** | [ ] conferi no livro |
| Quem vê a ameaça testa Vontade; quem passa não perde nada. | a DT dela | decisão nossa | **a conferir** | [ ] conferi no livro |
| Dano pela metade e resistência juntos: primeiro a metade, depois a resistência. | arredonda para baixo | decisão nossa | **a conferir** | [ ] conferi no livro |
| Morrendo e enlouquecendo contam um turno no começo da vez da pessoa. | 1 por turno | decisão nossa | **a conferir** | [ ] conferi no livro |
| Casas que cada tamanho ocupa no mapa. Só muda o desenho. | 1, 1, 1, 2, 3 e 6, do minúsculo ao colossal | decisão nossa | **a conferir** | [ ] conferi no livro |

## Carga e patente

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Quantos espaços a Força carrega. | 5 por ponto; 2 com Força 0 | CQ, DO | confirmado | [ ] conferi no livro |
| Dá para levar mais, sobrecarregado. | até o dobro | DO, FV | confirmado | [ ] conferi no livro |
| Sobrecarregado anda menos. | −3 m | DO, FV | confirmado | [ ] conferi no livro |
| Sobrecarregado perde nas perícias de carga. | −5 | só DO | **a conferir** | [ ] conferi no livro |
| Sobrecarregado perde na Defesa. | −5 | só FV | **a conferir** | [ ] conferi no livro |
| Deslocamento normal. | 9 m | DO, FV | confirmado | [ ] conferi no livro |
| Prestígio de cada patente. | 0, 20, 50, 100, 200 | DO, FV | confirmado | [ ] conferi no livro |
| Itens I/II/III/IV de cada patente. | 2/0/0/0, 3/1/0/0, 3/2/1/0, 3/3/2/1, 3/3/3/2 | DO, FV | confirmado | [ ] conferi no livro |
| Vestimenta e utensílio ajudam numa perícia. | +2 | só FV | **a conferir** | [ ] conferi no livro |

## NEX

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Habilidade de trilha. | 10%, 40%, 65% e 99% | CQ, DO | confirmado | [ ] conferi no livro |
| Poder de classe. | 15%, 30%, 45%, 60%, 75% e 90% | CQ, DO | confirmado | [ ] conferi no livro |
| A habilidade da classe melhora. | 25%, 55% e 85% | CQ, DO | confirmado | [ ] conferi no livro |
| Versatilidade: um poder ou a primeira habilidade de outra trilha. | 50% | CQ e HR, com detalhes vagos | **a conferir** | [ ] conferi no livro |
| Afinidade melhora o poder paranormal do mesmo elemento. Está só escrita no poder, o site não calcula. | 50% | só HR, sem detalhes | **a conferir** | [ ] conferi no livro |

## Rituais

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Custo por círculo. | 1, 3, 6 e 10 PE | CQ, HR, DO | confirmado | [ ] conferi no livro |
| Círculos do ocultista. | 1º no 5%, 2º no 25%, 3º no 55%, 4º no 85% | CQ, HR | confirmado | [ ] conferi no livro |
| Rituais no começo. | 3 | HR, DO | confirmado | [ ] conferi no livro |
| Rituais novos a cada NEX. | 1 | só DO | **a conferir** | [ ] conferi no livro |
| A DT para resistir. | 10 + limite de PE + Presença | CQ, HR | confirmado | [ ] conferi no livro |
| O preço: teste de Ocultismo depois de conjurar. | DT 20 + PE gasto | CQ, HR | confirmado | [ ] conferi no livro |
| Falhar no preço tira Sanidade. | igual ao PE gasto | CQ, HR | confirmado | [ ] conferi no livro |
| Ritual de Medo cobra Sanidade sempre. | igual ao PE gasto | CQ, HR | confirmado | [ ] conferi no livro |
| Elemento, círculo, custo, alcance e duração dos rituais. | 81 dos 85 batem | DO, GR | confirmado | [ ] conferi no livro |
| Custo das formas maiores do Desacelerar Impacto. O site não mostra as formas. | +3 numa fonte só | DO e GR discordam | **a conferir** | [ ] conferi no livro |
| Ciclo dos elementos. | Morte vence Sangue, Energia vence Morte, Conhecimento vence Energia, Sangue vence Conhecimento | só CQ | **a conferir** | [ ] conferi no livro |

## Descanso

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Dormir devolve PV e PE; relaxar devolve Sanidade. | o limite de PE | DO, NE | confirmado | [ ] conferi no livro |
| O conforto muda quanto. | ½, 1, 2 ou 3 vezes | DO, NE | confirmado | [ ] conferi no livro |
| Relaxar junto rende mais. | +1 por pessoa que relaxa | DO, NE | confirmado | [ ] conferi no livro |
| Cada pessoa faz até duas ações por descanso. | 2 | DO, NE | confirmado | [ ] conferi no livro |

## Condições

| Regra | Número | Fonte | Situação | No livro |
|---|---|---|---|---|
| Perdem um dado: abalado (tudo), fraco (corpo), frustrado (mente). | −1 dado | DO, NE | confirmado | [ ] conferi no livro |
| Perdem dois: apavorado, debilitado, esmorecido, cego, fascinado (Percepção), surdo (Iniciativa). | −2 dados | DO, NE | confirmado | [ ] conferi no livro |
| Tiram Defesa: vulnerável, desprevenido, indefeso. | 2, 5 e 10 | DO, NE | confirmado | [ ] conferi no livro |
| Caído muda a Defesa. O mestre aplica na hora, porque depende da distância. | −5 de perto, +5 de longe | DO, NE | confirmado | [ ] conferi no livro |
| Receber de novo piora: abalado, fraco, debilitado, fatigado, exausto, frustrado. | vira a condição seguinte | DO, NE | confirmado | [ ] conferi no livro |
| Efeitos iguais não somam. | vale o pior | DO, NE | confirmado | [ ] conferi no livro |
| Lento anda a metade. | arredonda para baixo, de 1,5 em 1,5 m | DO, NE | confirmado | [ ] conferi no livro |
| Em chamas e sangrando machucam por turno. | 1d6 | DO, NE | confirmado | [ ] conferi no livro |

## O que a versão 1.3 mudou

Todas vêm só de RA, o registro de atualizações da 1.3, por resumo público.

| Regra | Número | No site | Situação | No livro |
|---|---|---|---|---|
| Golpe Pesado: a arma corpo a corpo causa mais um dado do mesmo tipo. | +1 dado | já estava assim | **a conferir** | [ ] conferi no livro |
| Disparo Impactante: com arma de fogo, derruba, desarma, empurra ou quebra em vez de causar dano. | 2 PE | o texto não dizia "arma de fogo" | **a conferir** | [ ] conferi no livro |
| Lâmina Maldita: quem já conhece o ritual paga a mais para conjurá-lo com ação de movimento. | +1 PE | o texto não ligava o custo ao movimento | **a conferir** | [ ] conferi no livro |
| Transfigurar Água: evaporar não causa mais dano extra em criaturas de Morte. | nenhum extra | já estava assim | **a conferir** | [ ] conferi no livro |
| Transfusão Vital: quem conjura perde os PV, e a resistência a dano não reduz. | até 30 PV | o texto não dizia | **a conferir** | [ ] conferi no livro |
| Punhos Enraivecidos: soma no dano, em vez de causar só isso. | +1d8 | não existe no site | **a conferir** | [ ] conferi no livro |
| Perda de vida é diferente de dano: a resistência a dano não reduz. | tudo passa | faltava; agora o mestre escolhe "Perda de vida" ao aplicar dano | **a conferir** | [ ] conferi no livro |
| Enlouquecendo acaba com Diplomacia, mais difícil a cada vez na cena, ou com cura de Sanidade. | 3 turnos; DT 20, +5 por vez; 1 de Sanidade | já estava assim | **a conferir** | [ ] conferi no livro |
| Sangrando: alguém estabiliza com uma ação completa e Medicina. | DT 20 | o texto não dizia | **a conferir** | [ ] conferi no livro |
| Medidor de estabilidade da Membrana na lista de itens. | categoria II, 1 espaço | já estava na lista | **a conferir** | [ ] conferi no livro |
