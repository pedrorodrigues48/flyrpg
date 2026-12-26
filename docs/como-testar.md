# Como rodar e testar o FlyRPG

## 1. Os testes automáticos (o jeito rápido)

1. Abra o **Docker Desktop** e espere a baleia ficar verde.
2. No terminal, na pasta do projeto:

```bash
./testar.cmd
```

Ele confere primeiro as telas (TypeScript, ESLint e os testes do Vitest, em segundos) e depois a API. Diz `OK` ou `QUEBROU`, e mostra qual teste falhou. Os testes da API sobem um PostgreSQL de verdade no Docker (Testcontainers) e apagam tudo no fim.

Na primeira vez, baixe as dependências das telas (uns 40 MB de download): `cd frontend`, `npm install` e `cd ..`.

### Os testes no navegador

```bash
./ponta-a-ponta.cmd
```

O Edge que já vem no Windows abre o FlyRPG sozinho e faz o que uma pessoa faria: cria conta e personagem, entra na mesa com dois navegadores, luta, compra na loja, abre no celular e sem internet. São 26 testes, em uns 3 minutos.

Ele usa um banco próprio, vazio, que some no fim. O seu banco não é lido nem mudado. As portas também são outras (5433, 8090 e 5183).

## 2. Subir o FlyRPG

```bash
./rodar.cmd
```

- Ele abre uma janela nova, **FlyRPG - telas**, com as telas (Vite). A API sobe no terminal onde você rodou o comando.
- Quando a API fica pronta, o navegador abre sozinho em **http://localhost:5173**.
- Ele recompila tudo antes de subir (`clean`), igual ao `./testar.cmd`. Assim a API nunca roda com classes velhas que o VS Code compilou sozinho, que fazem tudo responder 400 "Valor inválido".
- Se a porta 8080 (API) ou 5173 (telas) já estiver ocupada por um FlyRPG antigo, ele para e avisa: feche o antigo (Ctrl + C nas janelas dele) e rode de novo.
- No terminal da API, espere aparecer `Started FlyRpgApplication`. A API fica em **http://localhost:8080**.
- O Spring sobe o PostgreSQL do `docker-compose.yml` sozinho. O Flyway cria as tabelas na primeira vez.
- Pra parar: **Ctrl + C** no terminal da API e na janela das telas. O PostgreSQL para junto, e os dados continuam guardados no volume do Docker.
- Pra apagar todos os dados e começar do zero: `docker compose down -v`.

### No Linux ou no macOS

Os arquivos `.cmd` são do Windows. Nos outros, com o Docker aberto e as dependências das telas já baixadas:

```bash
./mvnw clean spring-boot:run     # a API; o banco sobe junto
cd frontend && npm run dev       # as telas, em outro terminal
./mvnw clean test                # os testes da API
cd frontend && npm run conferir  # os testes das telas
```

### Segredos (opcional)

Para desenvolver não precisa. Se quiser, copie `.env.example` para `.env`. Sem `FLYRPG_TOKEN_SEGREDO`, a API sorteia a chave dos logins a cada vez que sobe, e todo mundo entra de novo.

## 3. Testar a Etapa E em 10 minutos

O que é novo: escolher o sistema, o agente e a campanha do OP 1.3.

**Antes de tudo:** Docker aberto e `./rodar.cmd`. Se o seu banco é de antes da Etapa E, ele muda sozinho até a versão 37: espere o `Started FlyRpgApplication`. O backup de antes está em `D:\Projetos\backups-flyrpg` (`flyrpg-antes-da-etapa-e-2026-12-25.dump`). Prefere não mexer no seu banco ainda? Use `./ponta-a-ponta.cmd --abrir` e entre em **http://localhost:5183**: lá tudo é vazio e some no fim.

**1. O que você já tinha (1 min)**
1. Entre. Aparece **O que vamos jogar?** Abra o D&D 5e.
2. Abra um personagem antigo. PV, CA e mochila têm de ser os mesmos.
3. Clique em **D&D 5e**, ao lado do FlyRPG: volta para a escolha.

**2. Um agente (3 min)**
1. Abra o cartão **OP 1.3**, clique em **Usar um pronto** e escolha o combatente.
2. Clique numa perícia. Aparecem todos os d20, e só um vale.
3. Aba **Combate**: clique na arma. Sai o ataque e o dano.
4. Tire 5 de Vida e 5 de Sanidade nos botões do topo.
5. Clique em **Subir para 10%**, escolha a trilha e confirme. Na ficha, **Desfazer o último** volta tudo.

**3. A mesa do mestre (4 min)**, com outra conta numa janela anônima
1. **Campanhas**, dê um nome e clique em **Criar e ser o mestre**.
2. Aba **Ajustes**, **Copiar link**. Abra o link na janela do jogador e entre com o agente.
3. Aba **Preparar**, **Ameaças**, **Criar ameaça**. Dê nome, PV, Defesa e uma ação. Em **Mais opções**, preencha **Susto ao ver** com 15. Salve.
4. **Preparar**, **Encontros**: junte a ameaça e salve.
5. Aba **Mesa**: escolha o encontro e clique em **Começar combate**. O jogador rola a iniciativa na janela dele.
6. Nas opções da ameaça, abra **Ações** e clique em **Rolar o susto de quem vê**. Depois role a ação dela e aplique o dano. A ficha do jogador muda na hora.
7. O jogador vê a ameaça na ordem, mas nunca a Defesa nem os PV dela.
8. Abra o **Escudo do Mestre**: todos os números do grupo numa lista.

**4. O quadro de pistas e o NEX (2 min)**
1. Aba **Mundo**, **Nova sessão**. Crie duas, uma no passado e outra no futuro: a próxima é o papel amarelo.
2. Aba **Preparar**, em **Handouts**, crie um e clique em **Revelar**. O jogador recebe um envelope pardo em **Mundo**.
3. Aba **Grupo**, **Dar ao grupo**. Na ficha do jogador aparece até onde o mestre liberou.
4. Troque o dia pela noite no sol ou na lua do topo, e aperte F12 e Ctrl + Shift + M para ver no celular.

Achou um número estranho? Procure a linha em [op-regras.md](op-regras.md): 33 delas estão marcadas "a conferir".

## 3a. Usar as telas do D&D

Com o `./rodar.cmd` no ar, no navegador em **http://localhost:5173**:

1. **Criar conta:** clique em "Criar conta", preencha nome, e-mail e senha (de 8 a 72 caracteres). Depois escolha **D&D 5e**.
2. **Criar o Thorin:** "Criar personagem". Anão da Colina, Guerreiro, Acólito. Em atributos, "Valores padrão": Força 15, Constituição 14, Sabedoria 13, Carisma 12, Destreza 10, Inteligência 8. Perícias: Atletismo e Percepção. Nome: Thorin.
3. **Ficha:** confira CA 10, PV 14 e Percepção passiva 14. Clique em **Atletismo**: o resultado aparece na bandeja de dados, à direita (no celular, no pé da tela).
4. **Vantagem:** na bandeja, marque "Vantagem" e clique em **Força**. Ela rola dois d20 e risca o menor.
5. **PV e condições:** sofra 20 de dano. O Thorin cai (0 PV) e aparecem os testes contra a morte. Cure 5, adicione "Envenenado", faça um descanso curto.
6. **Inventário:** em "Adicionar itens", busque "cota", abra a Cota de Malha e clique em **Ganhar**. Em "Armadura", vista a Cota de Malha: a CA no topo vira 16. Para criar um item seu, clique em **Criar item**.
7. **Subir de nível:** no topo da ficha, "Subir para o nível 2". No nível 4 ele pede o aumento de atributo.
8. **Magias:** o Guerreiro não conjura. Crie uma maga (Alto Elfo, Mago) e, na aba Magias, clique em "Mudar a lista": escolha 3 truques e as magias preparadas. Conjure Mísseis Mágicos (gasta um espaço) e Detectar Magia "Como ritual" (não gasta).
9. **Diário:** escreva uma anotação da sessão e salve.

Se uma tela disser que "A API não respondeu", a API ainda está subindo: espere o `Started FlyRpgApplication` e tente de novo.

## 3b. Usar a campanha de D&D (o mestre), nas telas

Você precisa de duas contas para ver os dois lados: uma janela normal e uma anônima. A campanha tem cinco abas: **Mesa**, **Grupo**, **Preparar** (só o mestre), **Mundo** e **Ajustes**.

1. **Conta do mestre (Ana):** crie a conta e vá em **Campanhas**. Preencha o nome (A Mina Perdida) e clique em **Criar e ser o mestre**.
2. **Conta do jogador (Pedro):** na outra janela, crie a conta e o Thorin (passo 2 acima). Na janela da Ana, aba **Ajustes**, clique em **Copiar link** e abra o link na janela do Pedro. Escolha o Thorin e entre.
3. **Escudo do Mestre:** na aba **Mesa** da Ana, o botão embaixo do mapa abre PV, CA, percepção passiva, CD de magia e condições de cada personagem. Clique no nome do Thorin: abre a ficha dele **só para leitura**. Na janela do Pedro esse botão não existe.
4. **Rolagens da mesa:** o Pedro rola um d20 e aparece na hora em **Conversa e rolagens** da Ana. Na janela da Ana, marque **Rolagem secreta** e role: o Pedro não vê.
5. **Sessões:** aba **Mundo**, "Nova sessão": título, data, resumo e **notas privadas**. Na janela do Pedro, a sessão aparece só com o resumo.
6. **Bestiário:** aba **Preparar**. Busque "carnical" (sem acento): acha o Carniçal. Abra o Goblin, clique em **Criar variação**, mude o nome para "Goblin Chefe", CA 17, PV 21 e salve.
7. **Encontros:** aba **Preparar**. Busque "goblin", adicione 3 e veja a dificuldade para o grupo mudar com a quantidade. Dê um nome e salve.
8. **Iniciativa:** na aba **Mesa**, escolha o encontro, deixe marcado que os personagens entram e clique em **Começar combate**. Use **Rolar iniciativa** e **Próximo turno**. Nas opções de um goblin, mude o PV com −5/−1/+1/+5 e ponha uma condição. O Pedro vê a ordem e a faixa do monstro ("Ferido"), nunca o PV exato.
9. **Wiki:** aba **Mundo**. Crie um NPC com segredos e deixe sem revelar: o Pedro não o vê. Clique em **Revelar**: ele aparece, sem os segredos.
10. **Tesouros e baú:** aba **Mundo**. Marque o Thorin, 50 de ouro, busque "corda" e adicione. **Entregar**. Na ficha do Pedro, o inventário já tem as moedas e a corda.
11. **Ferramentas:** no menu, sorteie nomes, tavernas e ganchos, e consulte as tabelas.
12. **Compêndio:** no menu, abre um painel à direita, em qualquer tela (inclusive na ficha). Digite "bola" na aba Magias. **Esc** fecha.

## 3c. Usar a mesa ao vivo, nas telas

Continue com as duas janelas (Ana mestra, Pedro jogador) na aba **Mesa**.

1. **Quem está na mesa:** ao lado das abas aparece a luz verde e "Na mesa agora: Ana (mestre), Pedro". Feche a janela do Pedro: o nome dele some da outra em instantes. Se a luz estiver apagada, a mesa ao vivo caiu e a tela busca de tempos em tempos.
2. **Conversa ao vivo:** o Pedro escreve em **Conversa e rolagens**: aparece na janela da Ana sem recarregar.
3. **Iniciativa ao vivo:** a Ana começa um combate (passo 8 da seção anterior). No mesmo instante o Pedro vê a ordem, e ela muda nas duas janelas a cada turno.
4. **Handouts:** na aba **Preparar**, a Ana cria uma carta com título, texto e uma imagem (PNG, JPEG ou WebP; a tela reduz para 1024 px). Ela fica **Escondida**. Clique em **Revelar**: o Pedro recebe a carta lacrada na aba **Mundo** e abre com um clique. **Esconder** tira de novo.
5. **Agenda da mesa:** na aba **Grupo**, cada um marca os períodos em que pode jogar. O número é quantos podem, e o texto abaixo diz os melhores horários.
6. **Mapa:** na aba **Mesa**, o Pedro clica em **Pôr Thorin**; a Ana vê a ficha aparecer. Para mover: toque na ficha e depois numa casa vazia (ou use as setas do teclado). O Pedro só move o Thorin; a Ana move tudo.

Para ver o WebSocket por dentro: a conexão é `ws://localhost:5173/ws/mesa?campanha=ID&token=...` (o Vite repassa para a API). Sem token válido ou sem ser da campanha, o servidor recusa.

## 3d. Testar a Etapa D inteira, em 3 partes

Cada parte leva até 10 minutos e funciona sozinha. A ordem vai da mais importante para a menos.

### Parte 1 · O que você já tinha e jogar de verdade (10 min)

**Antes de tudo:** Docker aberto e `./rodar.cmd`. O banco se atualiza sozinho: espere o `Started FlyRpgApplication`. Os backups estão em `D:\Projetos\backups-flyrpg`; se algo sair errado, o jeito de voltar está em "Decisões", no [etapa-d.md](etapa-d.md).

1. **Entre de novo.** Os logins antigos deixaram de valer, uma vez só.
2. **Abra um personagem antigo.** PV, CA, perícias e mochila têm de ser os mesmos de antes. Se aparecer um aviso do que falta escolher (subclasse, por exemplo), é esperado.
3. **Ataque:** em **Ataques**, clique numa arma. Sai o acerto e o dano de uma vez. Se ele não tiver arma, busque uma no Inventário e clique em **Ganhar**.
4. **Personagem novo em 10 segundos:** em Personagens, clique em **Usar um pronto**, escolha o Mago. Na aba **Magias**, conjure Raio de Fogo: rola o ataque e o dano.
5. **Suba o mago para o nível 2**, clique em **Voltar para a ficha** e escolha a subclasse na aba **Características**. Depois abra **XP e nível** e clique em **Desfazer o nível 2**: volta tudo.
6. **Combate com duas contas** (uma janela normal, uma anônima). O mestre monta um encontro com 2 goblins e começa o combate. O jogador rola a própria iniciativa na aba **Mesa**.
7. O mestre abre **Ações** de um goblin, rola a arma dele e aplica o dano no jogador. O PV muda na ficha do jogador sem recarregar.
8. O mestre abre o registro do combate e clica em **Desfazer**: o PV volta.

### Parte 2 · A mesa do mestre (10 min)

1. **Conteúdo próprio:** com o jogador, abra **Compêndio**, aba Itens, digite um nome que não existe e clique em **Criar "..."**. Salve. Abra o item, clique em **Liberar para a campanha** e peça.
2. Com o mestre, a aba **Preparar** mostra o número de pedidos. Abra **Conteúdo** e aprove. O item aparece para os dois com a etiqueta "Da campanha".
3. **Mapa com névoa:** na aba **Mesa**, abra **Preparar o mapa** e escolha uma imagem. O jogador vê tudo preto. Clique em **Revelar** e marque uma área: só ela aparece para ele.
4. **Loja:** na aba **Mundo**, em **Lojas**, crie uma, ponha um item e abra para os jogadores. Compre com o jogador: o dinheiro sai e o item entra na mochila.
5. **Dois cliques rápidos em Comprar:** ou compra dois e paga dois, ou compra um só. Nunca leva dois pagando um.
6. **Tesouros e baú:** na aba **Mundo**, sorteie um tesouro e entregue. Recompense o grupo com XP ou inspiração.
7. **Calendário**, também na aba **Mundo**, e, em Ferramentas, **Criar tabela** (um resultado por linha) e rolar.

### Parte 3 · Conta, papel e celular (10 min)

1. **PDF:** no fim da ficha, **Ficha em PDF** e depois **Salvar em PDF ou imprimir**.
2. **Duplicar** e **Exportar arquivo**, no mesmo lugar. Importe o arquivo na lista de personagens.
3. **Minha conta** (clique no seu nome, no topo): mude para **Noite** e a letra para **Maior**. Volte se preferir.
4. **Trocar a senha** com a conta aberta em duas janelas: a outra cai ao mudar de tela.
5. **Baixar meus dados:** abra o arquivo no VS Code. Tem de haver só o que é seu, e nunca a sua senha: a palavra aparece só no aviso do começo.
6. **Apagar a conta:** use uma conta de teste. Se ela mestra uma campanha com outra pessoa, o FlyRPG avisa e não deixa.
7. **Teclado,** na ficha: `6` rola um d20, `V` liga a vantagem, `-` tira 1 PV.
8. **Celular no PC:** aperte F12 e depois Ctrl + Shift + M. Veja a ficha, os dados (com o d100) e a agenda.
9. **Sem internet:** feche o `./rodar.cmd`. Rode `./ponta-a-ponta.cmd --abrir` (leva 1 a 2 minutos), entre em **http://localhost:5183** e crie uma conta e um personagem: esse banco é outro, vazio, e some no fim. Abra a ficha, pare com Ctrl + C e recarregue a página. A ficha continua lá, só para ler.

## 4. Testar a API no navegador (Swagger)

Abra **http://localhost:8080/swagger-ui.html**. Cada endpoint tem um botão **Try it out**.

1. **Cadastrar:** `POST /api/contas` com:
   ```json
   { "email": "pedro@flyrpg.dev", "senha": "dado-de-vinte", "nome": "Pedro" }
   ```
2. **Entrar:** `POST /api/contas/login` com o mesmo e-mail e senha. Copie o valor de `token` da resposta.
3. **Authorize:** clique no cadeado lá em cima, cole o token e confirme. A partir daqui, toda chamada leva o token.
4. **Criar o Thorin:** `POST /api/personagens` com:
   ```json
   { "nome": "Thorin", "raca": "anao-da-colina", "classe": "guerreiro", "antecedente": "acolito",
     "metodo": "VALORES_PADRAO",
     "atributos": { "forca": 15, "destreza": 10, "constituicao": 14,
                    "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
     "periciasDaClasse": ["ATLETISMO", "PERCEPCAO"] }
   ```
   Anote o `id` da resposta.
5. **Ver a ficha:** `GET /api/personagens/{id}/ficha`. Confira: PV máximo 14, CA 10, Atletismo +4.
6. **Vestir uma armadura:**
   - `POST /api/personagens/{id}/inventario/itens` com `{ "codigo": "cota-de-malha" }`.
   - `PUT /api/personagens/{id}/inventario/equipamento` com `{ "armadura": "cota-de-malha" }`.
   - Veja a ficha de novo: a CA virou 16.
7. **Rolar dados:** `POST /api/rolagens` com `{ "expressao": "1d20+5", "modo": "VANTAGEM" }`. O histórico fica em `GET /api/rolagens`.

Os códigos de raças, classes, itens e magias estão no compêndio, que abre sem login: `GET /api/compendio/racas`, `/classes`, `/itens`, `/magias?classe=mago`.

## 5. Testar no Postman

1. No Postman: **Import** → escolha `docs/postman/flyrpg-etapa-a.postman_collection.json`.
2. Rode as pastas **na ordem** (1 · Conta, 2 · Compêndio...).
   - "Entrar" guarda o token sozinho. Não precisa copiar nada.
   - "Criar o Thorin" guarda o id do personagem, e as próximas pastas usam esse id.
   - A pasta 8 cria a Elara (maga) e passa a usar o id dela.
3. Se o cadastro der **409**, a conta já existe: siga pro "Entrar".

## 6. O que cada resposta de erro quer dizer

| Código | Quando | Exemplo |
|---|---|---|
| 400 | O pedido veio errado | E-mail inválido, JSON quebrado, `1d0` |
| 401 | Sem token, token vencido ou senha errada | Esqueceu o Authorize |
| 403 | O personagem é de outra pessoa | A Ana tentando ver o Thorin do Pedro |
| 404 | Não existe | Personagem 999 |
| 409 | Já existe, ou outra ação chegou junto | Cadastrar o mesmo e-mail duas vezes |
| 413 | O arquivo é grande demais | Uma imagem de 50 MB |
| 422 | Quebra uma regra do jogo | Escolher 3 perícias de Guerreiro, conjurar sem espaço |
| 429 | Muitas senhas erradas | A sexta tentativa em 5 minutos |

Toda resposta de erro tem `title` e `detail`. As de regra do jogo também têm `erros`, com a lista do que está errado.

## 7. Olhar o banco por dentro (opcional)

Com a API rodando:

```bash
docker compose exec postgres psql -U flyrpg -c "select id, nome, classe, nivel, pv_atual from personagem"
```
