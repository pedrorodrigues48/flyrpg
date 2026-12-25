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
- [ ] V4 · Mesa: a campanha em abas, com a mesa toda numa tela só
- [ ] V5 · Trilha da campanha: as sessões num caminho até o X
- [ ] V6 · Criar personagem: painel que explica a escolha e mostra a ficha tomando forma
- [ ] V7 · Dados e momentos: bandeja nova, carta com lacre, subir de nível, borda da ficha
- [ ] V8 · Celular e revisão de todas as telas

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

## Como um sistema novo desenha os personagens

`src/sistemas/sistemas.ts` diz, para cada sistema, qual componente desenha o emblema. As telas do portal só usam `<Emblema>`: com foto, mostra a foto; sem foto, o que o sistema desenhar; sistema sem desenho, a inicial do nome.
