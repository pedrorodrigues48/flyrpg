# Cara nova do FlyRPG

Este arquivo é a **fonte da verdade** da troca de visual. Para continuar numa conversa nova, diga: **"segue o docs/visual.md"**.

Branch: `feat/visual` (sai da `feat/etapa-d`). Sem merge até o Pedro ver. Push no fim de cada bloco.
Os modelos aprovados ficam fora do repositório, em `D:\Projetos\flyrpg-visual`.

## A direção

Um **mapa de aventura**: fundo azul-esverdeado com curvas de nível, painéis de pergaminho com borda dupla de tinta, botões azul-petróleo. Vermelho só em perigo, vida crítica e detalhe de desenho (o X do mapa). Alegreya nos títulos, Alegreya Sans no texto e nos números, Alegreya Black no logo. O dia é o padrão; a noite é mar profundo.

O portal fala a língua do mapa, que serve para qualquer mundo. O que é do D&D (ficha, brasões, carta com lacre) fica no tema `dnd5e`.

## Blocos

- [x] V1 · Base: cores, letras, fundo, painéis, botões, campos, avisos e diálogos, de dia e de noite, em todas as telas. Menu novo
- [x] V2 · Entrar e criar conta: o mapa que junta vários mundos, convite e carregando
- [x] V3 · Personagens: cartões com brasão ou retrato e "Continuar jogando"
- [x] V4 · Mesa: a campanha em abas, com a mesa toda numa tela só
- [x] V5 · Trilha da campanha: as sessões num caminho até o X
- [x] V6 · Criar personagem: painel que explica a escolha e mostra a ficha tomando forma
- [x] V7 · Dados e momentos: bandeja nova, carta com lacre, subir de nível, borda da ficha
- [x] V8 · Celular e revisão de todas as telas

## Regras

- Mexer só nas telas. Se faltar um dado na API, acrescentar só na leitura, com teste de quem pode ver, sem migração. O jogador continua sem receber nada que é só do mestre.
- Contraste mínimo de 4,5 para texto nos dois modos, medido pelo teste, inclusive as cores de PV no pergaminho à noite. Campos e botões com pelo menos 44 px de altura no celular. Teclado, leitor de tela, tamanhos de letra e "reduzir movimento" continuam funcionando.
- Sem biblioteca nova de interface ou animação, e sem imagem baixada da internet. O app instalado e a ficha sem internet continuam funcionando, com as letras novas.
- Abrir cada tela no navegador e olhar o print antes de fechar o bloco.
- Se um teste cair porque o botão mudou de lugar, atualizar o caminho no teste, sem deixar de conferir o que ele conferia.
- Usar o ambiente à parte (`ponta-a-ponta`), nunca o banco do Pedro. Não mexer em `docs/estudo-com-claude-chat.md`.
- Commits pequenos. Push no fim de cada bloco, só com o `./testar.cmd` em OK. No fim de V4 e de V8, rodar também os testes no navegador.
- Decisão que seria do Pedro: escolher a mais simples e fácil de desfazer, anotar aqui e seguir.

## Como as cores funcionam

- `styles/temas/flyrpg.css` é o tema de todas as telas e a base dos outros. `styles/temas/dnd5e.css` só escreve o que é do D&D.
- As telas usam `--ds-sup-*` (de "superfície"): texto, borda, perigo, botão... Direto no fundo valem as cores da mesa; dentro de um painel (`.ds-folha`, `.folha` ou um diálogo), as do pergaminho. O mesmo componente serve nos dois.
- **Um sistema novo** entra com um arquivo de tema (cores, letras, formas, enfeites). O `tema.test.tsx` prova isso com um sistema inventado.

## Decisões

- **Claro e escuro viraram Dia e Noite** em Minha conta. O dia é o padrão para quem nunca mexeu em nada. Quem já tinha mudado qualquer coisa em Aparência (até só a letra) tem o modo guardado junto, e continua nele.
- **O `testar.cmd` agora diz ao Testcontainers onde está o Docker.** Os dois processos da API às vezes procuravam o canal do Docker no mesmo instante e o Windows respondia "não existe" (reproduzido fora dos testes). É a única mudança fora das telas neste bloco.
- **Entrar, no computador:** o mapa aparece sempre inteiro. Janela mais larga ganha mar; mais alta, ganha litoral. Em janela com menos de 1240 px de largura vale o desenho do celular, senão o formulário taparia o navio.
- **A serpente foi um pouco para a esquerda** do modelo, para o formulário de criar conta não passar por cima dela em tela baixa.
- **A página do convite saiu de dentro do menu** e usa a tela do mapa, com um link para as campanhas.
- **"Continuar jogando"** mostra a campanha da sessão marcada mais próxima. Uma sessão que começou há menos de 6 horas ainda conta. Sem nenhuma marcada, mostra a campanha em que a pessoa entrou por último; sem campanha, não aparece.
- **API nova, só leitura:** `GET /api/inicio` (PV máximo, faixa, se tem retrato, campanhas do personagem e a mesa para continuar), com teste de quem pode ver. Ela não fica guardada no aparelho; sem internet, o cartão mostra só o PV atual.
- **Brasão:** a classe dá o símbolo; o número do personagem dá uma de 6 cores e uma de 5 divisões, então não muda sozinho. Classe criada na mesa ganha uma estrela.
- **Mesa, no computador:** a tela cabe na janela e cada coluna rola por dentro. Com menos de 1100 px de largura, um painel por vez, com três botões em cima.
- **Conversa e rolagens** viraram uma lista só, na ordem em que aconteceu, com a mais nova embaixo. "Escrever a rolagem" (2d6+3, com o motivo) e "Nova marca" no mapa ficam fechados até a pessoa tocar, para sobrar espaço.
- **"Rolagem secreta"** agora vale também para os botões d4 a d100, não só para a rolagem escrita.
- **Na iniciativa,** os botões de cada um (condição, tirar, ações) ficam na setinha; quem está na vez já vem aberto.
- **Trilha:** substitui a lista de sessões e o quadro "Na última sessão". Ela já abre na última que tem resumo. Com mais de 3 linhas de pontos, começa pelas mais novas e um botão mostra as antigas. Sessão sem data mas com resumo conta como jogada. A tela deixou de usar `GET /sessoes/ultima`, que continua na API.
- **Criar personagem:** tocar numa raça ou num antecedente já escolhe (antes era abrir e depois tocar em "Escolher"). Trocar de ideia é tocar em outro. No celular, o topo mostra só o número dos outros passos.
- **API nova, só leitura:** `GET /api/personagens/previa` faz as contas da ficha com o que já foi escolhido e não grava nada. Um teste confere que os números são os mesmos da ficha criada depois. A CA aparece "sem armadura", porque o equipamento só é vestido na ficha.
- **As frases** que explicam raças, classes e antecedentes ficam em `src/sistemas/dnd5e/explicacoes.ts`, escritas para o FlyRPG. O que alguém cria mostra a descrição que a pessoa escreveu.
- **Cor dos dados:** seis cores, na bandeja e em Minha conta. Vale só no aparelho, como o dia e a noite. A mesa toda aparece na cor de quem está olhando, porque guardar a cor de cada pessoa pediria migração.
- **Resultado:** o total aparece meio segundo depois do clique. Clicar nele pula a animação. Uma rolagem que já estava lá quando a tela abriu aparece parada.
- **Cartas:** quais a pessoa já abriu fica guardado no aparelho; em outro aparelho elas chegam lacradas de novo. A que chega durante o jogo aparece num canto, sem tomar a tela, com "Abrir depois". O número na aba Mundo conta as que falta abrir. Os handouts do jogador subiram para logo abaixo da trilha.
- **Vida na ficha:** a moldura fica âmbar com metade do PV e vermelha e mais grossa com um quarto. Caído ou morto, a ficha perde a cor, mas o PV, os testes contra a morte e os dados continuam com cor.
- **Ficha no celular:** a faixa fixa caiu de 240 para cerca de 140 px, com PV, temporários, CA, iniciativa, deslocamento e o botão "Dados", que antes flutuava em cima do conteúdo. Perícias e salvaguardas ficam em duas colunas (uma só, com a letra maior).
- **Nomes compridos:** no topo e em "Na mesa agora" terminam em reticências, com o nome inteiro ao passar o mouse. No celular, o nome da campanha ocupa até duas linhas.
- **Rodapé da licença:** some só na Mesa do computador, que cabe inteira na janela. Nas outras telas continua.
- **O `testar.cmd` usa sempre a letra do disco maiúscula.** Com a pasta aberta como `d:\`, o Vitest carregava duas cópias dele mesmo e todos os testes das telas caíam.
- **Prints do README:** a cena é inventada (Marina, Caio e Lia; Borin e Elara), no ambiente à parte. Entraram dois: a tela de entrar e a trilha.

## Revisão das telas (V8)

As 46 telas foram abertas em 390, 768, 1440 e 1920 px, de dia e de noite, com contas vazias e com uma mesa cheia (8 jogadores, nomes de até 80 letras, 40 itens, 32 entradas na wiki). Um roteiro apontou o que passava da tela, texto cortado e botão com menos de 44 px no celular; tudo foi corrigido, menos as fichas do mapa, abaixo.

**Em aberto**

- No celular, a ficha no mapa tem o tamanho da casa (29 px em mapa de 10 casas ou mais à vista), menor que os 44 px. Aumentar a área de toque faria uma ficha tapar a vizinha.
- `GET /api/campanhas/{id}/sessoes/ultima` ficou sem uso nas telas.

## Como um sistema novo desenha os personagens

`src/sistemas/sistemas.ts` diz, para cada sistema, qual componente desenha o emblema e a carta fechada. As telas do portal só usam `<Emblema>` e `<Carta>` (sem desenho, um botão comum). O emblema: com foto, mostra a foto; sem foto, o que o sistema desenhar; sistema sem desenho, a inicial do nome.

## V4 · Para onde foi cada função da página da campanha

| O que a página única tinha | Onde fica agora |
| --- | --- |
| Nome da campanha | No topo de todas as abas |
| Etiqueta "Você mestra" | Ajustes ("Você é o mestre desta campanha") |
| Descrição | Ajustes |
| Quem está com a mesa aberta e aviso de desconectado | No topo de todas as abas |
| Escudo do Mestre (tabela do grupo) | Mesa, no botão "Escudo do Mestre" |
| Iniciativa: começar combate, ordem, turnos, dano, condições, ações dos monstros, registro e desfazer | Mesa, coluna da esquerda |
| Jogador rola a própria iniciativa e vê "É a sua vez" | Mesa, coluna da esquerda |
| Cartões de quem está na mesa, Abrir ficha e Remover | Grupo; na Mesa, sem combate, uma lista curta |
| Mapa: fichas, régua, ponto, névoa, marcas, monstros e preparar o mapa | Mesa, no meio |
| Rolagens da mesa e rolagem secreta | Mesa, coluna da direita |
| Chat | Mesa, coluna da direita, na mesma lista das rolagens |
| Agenda de quem pode jogar | Grupo |
| Seu personagem nesta mesa | Grupo |
| Bestiário, Encontros, Conteúdo (com os pedidos esperando) | Preparar; a aba também mostra quantos pedidos esperam |
| Handouts: criar, revelar, esconder, apagar | Preparar |
| Handouts revelados, para o jogador | Mundo |
| Na última sessão e Hoje no mundo | Mundo |
| Sessões: marcar, editar, resumo, notas privadas, apagar | Mundo |
| Wiki, Calendário, Tesouros e baú, Lojas | Mundo |
| Convidar: link, copiar, gerar outro código | Ajustes |
| Sair da campanha, Apagar campanha | Ajustes |

Endereços: `/campanhas/3` abre a Mesa; as outras são `/grupo`, `/preparar`, `/mundo` e `/ajustes`. Os antigos (`/bestiario`, `/wiki`, `/lojas`...) são os mesmos e agora aparecem com as abas em cima.
